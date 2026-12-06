
package dev.kayquemiguel.aegis.detection.pipeline;

import dev.kayquemiguel.aegis.detection.DetectionEngine;
import dev.kayquemiguel.aegis.detection.DetectionEngineFactory;
import dev.kayquemiguel.aegis.detection.application.DetectionAlertWritePort;
import dev.kayquemiguel.aegis.detection.application.ImportRunPort;
import dev.kayquemiguel.aegis.ingestion.suricata.ImportReport;
import dev.kayquemiguel.aegis.ingestion.suricata.SuricataFlowParser;
import dev.kayquemiguel.aegis.ingestion.suricata.SuricataJsonlImporter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class SuricataDetectionPipeline {

    private final DetectionAlertWritePort alertService;
    private final ImportRunPort importRuns;
    private final DetectionEngineFactory engineFactory;

    public SuricataDetectionPipeline(
            DetectionAlertWritePort alertService,
            ImportRunPort importRuns,
            DetectionEngineFactory engineFactory
    ) {
        this.alertService = Objects.requireNonNull(
                alertService,
                "alertService is required"
        );

        this.importRuns = Objects.requireNonNull(
                importRuns,
                "importRuns is required"
        );

        this.engineFactory = Objects.requireNonNull(
                engineFactory,
                "engineFactory is required"
        );
    }

    @Transactional(rollbackFor = IOException.class)
    public DetectionPipelineReport process(
            Path path,
            String sensorId
    ) throws IOException {

        Objects.requireNonNull(
                path, "path is required"
        );

        // Valida o sensor antes de ler o arquivo.
        SuricataFlowParser parser =
                new SuricataFlowParser(sensorId);

        String normalizedSensor = sensorId.trim();

        try (VerifiedImportSnapshot snapshot =
                     VerifiedImportSnapshot.create(path)) {

            String sha256 = snapshot.sha256();

            boolean claimed = importRuns.claim(
                    normalizedSensor,
                    sha256
            );

            if (!claimed) {
                ImportReport previous =
                        importRuns.previousReport(
                                normalizedSensor,
                                sha256
                        );

                snapshot.verifySourceUnchanged();

                return new DetectionPipelineReport(
                        normalizedSensor,
                        previous,
                        0,
                        true
                );
            }

            SuricataJsonlImporter importer =
                    new SuricataJsonlImporter(
                            parser,
                            Clock.systemUTC()
                    );

            DetectionEngine engine = engineFactory.create();

            AtomicLong alertsPersisted =
                    new AtomicLong();

            ImportReport report = importer.importFile(
                    snapshot.path(),
                    event -> {
                        for (var alert : engine.evaluate(event)) {
                            alertService.save(alert);
                            alertsPersisted.incrementAndGet();
                        }
                    }
            );

            // Impede concluir a importacao se o
            // arquivo original mudou durante o trabalho.
            snapshot.verifySourceUnchanged();

            importRuns.complete(
                    normalizedSensor,
                    sha256,
                    report,
                    alertsPersisted.get()
            );

            return new DetectionPipelineReport(
                    normalizedSensor,
                    report,
                    alertsPersisted.get(),
                    false
            );
        }
    }
}
