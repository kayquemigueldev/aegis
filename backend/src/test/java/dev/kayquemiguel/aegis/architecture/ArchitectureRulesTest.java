package dev.kayquemiguel.aegis.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ArchitectureRulesTest {

    private static JavaClasses classes;

    @BeforeAll
    static void loadClasses() {
        classes = new ClassFileImporter()
                .withImportOption(
                        ImportOption.Predefined.DO_NOT_INCLUDE_TESTS
                )
                .importPackages("dev.kayquemiguel.aegis");
    }

    @Test
    void domainMustNotDependOnFrameworksOrOtherModules() {
        noClasses()
                .that()
                .resideInAPackage("..domain..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework..",
                        "jakarta.persistence..",
                        "..ingestion..",
                        "..detection..",
                        "..security.."
                )
                .check(classes);
    }

    @Test
    void ingestionMustNotDependOnSecurity() {
        noClasses()
                .that()
                .resideInAPackage("..ingestion..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("..security..")
                .check(classes);
    }

    @Test
    void ingestionMustNotPersistDetectionAlerts() {
        noClasses()
                .that()
                .resideInAPackage("..ingestion..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("..detection.persistence..")
                .check(classes);
    }

    @Test
    void detectionEngineMustNotDependOnInfrastructure() {
        noClasses()
                .that()
                .haveSimpleName("DetectionEngine")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework..",
                        "jakarta.persistence..",
                        "..detection.api..",
                        "..detection.persistence..",
                        "..detection.pipeline..",
                        "..security..",
                        "..ingestion.."
                )
                .check(classes);
    }


    @Test
    void detectionCoreMustRemainIndependentOfInfrastructure() {
        noClasses()
                .that()
                .resideInAPackage(
                        "dev.kayquemiguel.aegis.detection"
                )
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework..",
                        "jakarta.persistence..",
                        "..detection.api..",
                        "..detection.persistence..",
                        "..detection.pipeline..",
                        "..detection.config..",
                        "..ingestion..",
                        "..security..",
                        "..observability.."
                )
                .check(classes);
    }


    @Test
    void detectionApplicationMustNotDependOnHttp() {
        noClasses()
                .that()
                .resideInAPackage("..detection.application..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework.http..",
                        "org.springframework.web.."
                )
                .check(classes);
    }

    @Test
    void detectionApplicationMustNotDependOnSpringData() {
        noClasses()
                .that()
                .resideInAPackage("..detection.application..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("org.springframework.data..")
                .check(classes);
    }

    @Test
    void detectionApplicationMustNotDependOnSecurityFrameworkOrModule() {
        noClasses()
                .that()
                .resideInAPackage("..detection.application..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework.security..",
                        "..security.."
                )
                .check(classes);
    }

    @Test
    void detectionApplicationMustNotDependOnAdapters() {
        noClasses()
                .that()
                .resideInAPackage("..detection.application..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "..detection.api..",
                        "..detection.persistence.."
                )
                .check(classes);
    }

    @Test
    void detectionAlertControllerMustNotDependOnPersistence() {
        noClasses()
                .that()
                .haveSimpleName("DetectionAlertController")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "..detection.persistence.."
                )
                .check(classes);
    }


    @Test
    void sensorAccessPolicyMustNotDependOnHttp() {
        noClasses()
                .that()
                .haveSimpleName("SensorAccessPolicy")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework.http..",
                        "org.springframework.web.."
                )
                .check(classes);
    }

    @Test
    void securityApplicationMustNotDependOnHttpOrApi() {
        noClasses()
                .that()
                .resideInAPackage("..security.application..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework.http..",
                        "org.springframework.web..",
                        "..security.api.."
                )
                .check(classes);
    }


    @Test
    void securityApplicationMustNotDependOnPersistence() {
        noClasses()
                .that()
                .resideInAPackage("..security.application..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("..security.persistence..")
                .check(classes);
    }

    @Test
    void securityApiMustNotDependOnPersistence() {
        noClasses()
                .that()
                .resideInAPackage("..security.api..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("..security.persistence..")
                .check(classes);
    }


    @Test
    void securityApplicationMustNotDependOnSpringDao() {
        noClasses().that()
                .resideInAPackage("..security.application..")
                .should().dependOnClassesThat()
                .resideInAPackage("org.springframework.dao..")
                .check(classes);
    }

    @Test
    void securityApplicationMustNotDependOnJdbc() {
        noClasses()
                .that()
                .resideInAPackage("..security.application..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework.jdbc..",
                        "java.sql..",
                        "javax.sql.."
                )
                .check(classes);
    }

    @Test
    void adminUserServiceMustNotDependOnSpringTransactions() {
        noClasses()
                .that()
                .haveSimpleName("AdminUserService")
                .should()
                .dependOnClassesThat()
                .resideInAPackage(
                        "org.springframework.transaction.."
                )
                .check(classes);
    }

    @Test
    void adminTransactionPortMustNotDependOnSpring() {
        noClasses()
                .that()
                .haveSimpleName("AdminTransactionPort")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("org.springframework..")
                .check(classes);
    }

    @Test
    void adminUserServiceMustNotDependOnSpringSecurity() {
        noClasses()
                .that()
                .haveSimpleName("AdminUserService")
                .should()
                .dependOnClassesThat()
                .resideInAPackage(
                        "org.springframework.security.."
                )
                .check(classes);
    }

    @Test
    void securityAuditServiceMustNotDependOnSpringTransactions() {
        noClasses()
                .that()
                .haveSimpleName("SecurityAuditService")
                .should()
                .dependOnClassesThat()
                .resideInAPackage(
                        "org.springframework.transaction.."
                )
                .check(classes);
    }

    @Test
    void securityAuditServiceMustNotDependOnSpringSecurity() {
        noClasses()
                .that()
                .haveSimpleName("SecurityAuditService")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("org.springframework.security..")
                .check(classes);
    }

    @Test
    void alertPipelinesMustNotDependOnPersistenceAdapters() {
        noClasses()
                .that()
                .haveSimpleName("SuricataDetectionPipeline")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("..detection.persistence..")
                .check(classes);

        noClasses()
                .that()
                .haveSimpleName("AuthenticationDetectionPipeline")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("..detection.persistence..")
                .check(classes);
    }

    @Test
    void suricataPipelineMustNotDependOnImportRepository() {
        noClasses()
                .that()
                .haveSimpleName("SuricataDetectionPipeline")
                .should()
                .dependOnClassesThat()
                .haveSimpleName("ImportRunRepository")
                .check(classes);

        noClasses()
                .that()
                .haveSimpleName("SuricataDetectionPipeline")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("org.springframework.jdbc..")
                .check(classes);
    }

    @Test
    void durableAuthenticationProcessorMustNotDependOnInfrastructure() {
        noClasses()
                .that()
                .haveSimpleName("DurableAuthenticationProcessor")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "..detection.persistence..",
                        "org.springframework.jdbc..",
                        "java.sql.."
                )
                .check(classes);
    }

    @Test
    void importRunRepositoryMustResideInPersistence() {
        com.tngtech.archunit.lang.syntax.ArchRuleDefinition
                .classes()
                .that()
                .haveSimpleName("ImportRunRepository")
                .should()
                .resideInAPackage("..detection.persistence..")
                .check(classes);
    }

    @Test
    void adminUserServiceMustRemainInApplicationLayer() {
        com.tngtech.archunit.lang.syntax.ArchRuleDefinition
                .classes()
                .that()
                .haveSimpleName("AdminUserService")
                .should()
                .resideInAPackage("..security.application..")
                .check(classes);
    }
}
