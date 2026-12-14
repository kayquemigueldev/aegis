
package dev.kayquemiguel.aegis.security.application;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class AdminUserService {

    private static final Pattern IDENTIFIER =
            Pattern.compile(
                    "[A-Za-z0-9][A-Za-z0-9._-]{0,63}"
            );

    private final AdminUserReadPort readPort;
    private final AdminUserWritePort writePort;
    private final AdminPasswordHashPort encoder;
    private final AdminTransactionPort transactions;
    private final SecurityAuditService audit;

    public AdminUserService(
            AdminPasswordHashPort encoder,
            AdminTransactionPort transactions,
            SecurityAuditService audit,
            AdminUserReadPort readPort,
            AdminUserWritePort writePort
    ) {
        this.encoder = encoder;
        this.transactions = transactions;
        this.audit = audit;
        this.readPort = readPort;
        this.writePort = writePort;
    }

    public List<AdminUserView> listUsers() {
        return transactions.readOnly(() -> {
            return readPort.listUsers();
        });
    }

    public AdminUserView createAnalyst(
            String username,
            String password,
            Set<String> sensors
    ) {
        return transactions.required(() -> {
            validateIdentifier(username);
            validatePassword(password);
            validateSensors(sensors);

            UUID id = UUID.randomUUID();

            writePort.insertAnalyst(id, username, encoder.encode(password));

            writePort.insertSensors(id, sensors);

            audit.record(
                    "USER_CREATED",
                    id,
                    username,
                    "role=ANALYST; sensor_count="
                            + sensors.size()
            );

            return new AdminUserView(
                    id,
                    username,
                    "ANALYST",
                    true,
                    sensors.stream().sorted().toList()
            );
        });
    }


    public AdminUserView replaceSensors(
            UUID userId,
            Set<String> sensors
    ) {
        return transactions.required(() -> {
            validateSensors(sensors);

            requireAnalyst(userId);

            writePort.deleteSensors(userId);

            writePort.insertSensors(userId, sensors);

            AdminUserView updatedUser = findUser(userId);

            audit.record(
                    "USER_SENSORS_UPDATED",
                    userId,
                    updatedUser.username(),
                    "sensor_count=" + sensors.size()
            );

            return updatedUser;
        });
    }



    public AdminUserView setAnalystEnabled(
            UUID userId,
            boolean enabled
    ) {
        return transactions.required(() -> {
            int updated = writePort.setAnalystEnabled(userId, enabled);

            if (updated == 0) {
                throw new AdminUserException(
                        AdminUserException.Reason.NOT_FOUND,
                        "Analyst not found"
                );
            }

            AdminUserView updatedUser = findUser(userId);

            audit.record(
                    "USER_STATUS_UPDATED",
                    userId,
                    updatedUser.username(),
                    "enabled=" + enabled
            );

            return updatedUser;
        });
    }


    public void changeOwnPassword(
            String username,
            String currentPassword,
            String newPassword
    ) {
        transactions.required(() -> {
            validatePassword(newPassword);

            String existingHash = readPort
                    .activeAdminPasswordHash(username)
                    .orElseThrow(
                            () -> new AdminUserException(
                                    AdminUserException.Reason.FORBIDDEN,
                                    "Active administrator required"
                            )
                    );

            UUID adminId = readPort.findAdminIdByUsername(username);

            audit.record(
                    "ADMIN_PASSWORD_CHANGED",
                    adminId,
                    username,
                    "self-service password change"
            );

            if (!encoder.matches(
                    currentPassword,
                    existingHash
            )) {
                throw new AdminUserException(
                        AdminUserException.Reason.INVALID_REQUEST,
                        "Current password is incorrect"
                );
            }

            if (encoder.matches(
                    newPassword,
                    existingHash
            )) {
                throw new AdminUserException(
                        AdminUserException.Reason.INVALID_REQUEST,
                        "New password must be different"
                );
            }

            int updated = writePort.updateAdminPassword(username, existingHash, encoder.encode(newPassword));

            if (updated != 1) {
                throw new AdminUserException(
                        AdminUserException.Reason.CONFLICT,
                        "Password changed concurrently"
                );
            }
        });
    }

    private AdminUserView findUser(UUID userId) {
        return readPort.findUser(userId).orElseThrow(
                () -> new AdminUserException(
                        AdminUserException.Reason.NOT_FOUND,
                        "User not found"
                )
        );
    }

    private void requireAnalyst(UUID userId) {
        AdminUserView user = findUser(userId);

        if (!"ANALYST".equals(user.role())) {
            throw new AdminUserException(
                    AdminUserException.Reason.FORBIDDEN,
                    "Administrator cannot be modified here"
            );
        }
    }

    private static void validateIdentifier(
            String value
    ) {
        if (value == null
                || !IDENTIFIER.matcher(value).matches()) {
            throw new AdminUserException(
                    AdminUserException.Reason.INVALID_REQUEST,
                    "Invalid identifier"
            );
        }
    }

    private static void validateSensors(
            Set<String> sensors
    ) {
        if (sensors == null || sensors.size() > 100) {
            throw new AdminUserException(
                    AdminUserException.Reason.INVALID_REQUEST,
                    "Invalid sensor collection"
            );
        }

        for (String sensor : sensors) {
            validateIdentifier(sensor);
        }
    }

    private static void validatePassword(
            String password
    ) {
        if (password == null
                || password.length() < 16
                || password.getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {
            throw new AdminUserException(
                    AdminUserException.Reason.INVALID_REQUEST,
                    "Password must have at least 16 "
                            + "characters and at most "
                            + "72 UTF-8 bytes"
            );
        }
    }
}
