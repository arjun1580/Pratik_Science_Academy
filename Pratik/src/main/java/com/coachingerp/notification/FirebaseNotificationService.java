package com.coachingerp.notification;

import com.coachingerp.entity.Student;
import com.coachingerp.entity.StudentDeviceToken;
import com.coachingerp.entity.StudentPushToken;
import com.coachingerp.entity.StudentFee;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MulticastMessage;
import com.google.firebase.messaging.Notification;
import com.google.firebase.messaging.BatchResponse;
import com.google.firebase.messaging.SendResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ExecutionException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FirebaseNotificationService {

    @Async("notificationExecutor")
    public void sendAttendancePunchIn(Student student, List<StudentDeviceToken> tokens) {
        sendToStudentTokens(tokens, "Attendance Marked", "Your punch-in has been recorded.");
        log.info("attendance punch-in notification queued for studentId={}", student.getId());
    }

    @Async("notificationExecutor")
    public void sendAttendancePunchOut(Student student, List<StudentDeviceToken> tokens) {
        sendToStudentTokens(tokens, "Attendance Updated", "Your punch-out has been recorded.");
        log.info("attendance punch-out notification queued for studentId={}", student.getId());
    }

    @Async("notificationExecutor")
    public void sendExamResultNotification(Student student, List<StudentDeviceToken> tokens) {
        sendToStudentTokens(tokens, "Exam Results Published", "Your exam marks have been uploaded.");
        log.info("exam result notification queued for studentId={}", student.getId());
    }

    @Async("notificationExecutor")
    public void sendPaymentNotification(Student student, List<StudentDeviceToken> tokens, BigDecimal amount, BigDecimal remaining) {
        sendToStudentTokens(tokens, "Payment Recorded",
                "Amount paid: " + amount + ", remaining fee: " + remaining + ".");
        log.info("payment notification queued for studentId={}", student.getId());
    }

    @Async("notificationExecutor")
    public void sendAnnouncementNotification(List<StudentDeviceToken> tokens, String title, String body) {
        sendToStudentTokens(tokens, title, body);
        log.info("announcement notification queued count={}", tokens.size());
    }

    public MulticastDispatchResult sendAnnouncementMulticast(List<StudentPushToken> tokens, String title, String body, Long announcementId) {
        if (tokens == null || tokens.isEmpty()) {
            return new MulticastDispatchResult(0, List.of());
        }
        List<String> tokenValues = tokens.stream().map(StudentPushToken::getFcmToken).toList();
        List<String> invalidTokens = new ArrayList<>();
        int successCount = 0;
        for (List<String> chunk : partition(tokenValues, 500)) {
            try {
                MulticastMessage message = MulticastMessage.builder()
                        .addAllTokens(chunk)
                        .setNotification(Notification.builder()
                                .setTitle(title)
                                .setBody(body)
                                .build())
                        .putData("type", "announcement")
                        .putData("announcementId", String.valueOf(announcementId))
                        .build();
                BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(message);
                successCount += response.getSuccessCount();
                List<String> failedTokens = extractInvalidTokens(chunk, response);
                invalidTokens.addAll(failedTokens);
            } catch (Exception exception) {
                log.warn("Multicast announcement dispatch failed: {}", exception.getMessage());
            }
        }
        return new MulticastDispatchResult(successCount, invalidTokens);
    }

    private void sendToStudentTokens(List<StudentDeviceToken> tokens, String title, String body) {
        if (tokens == null || tokens.isEmpty()) {
            return;
        }
        tokens.forEach(token -> {
            try {
                Message message = Message.builder()
                        .setToken(token.getFcmToken())
                        .putData("title", title)
                        .putData("body", body)
                        .build();
                FirebaseMessaging.getInstance().sendAsync(message).get();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                log.warn("Notification interrupted for token={} reason={}", token.getId(), exception.getMessage());
            } catch (ExecutionException exception) {
                log.warn("Notification delivery failed for token={} reason={}", token.getId(), exception.getMessage());
            } catch (Exception exception) {
                log.warn("Notification build failed for token={} reason={}", token.getId(), exception.getMessage());
            }
        });
    }

    private List<String> extractInvalidTokens(List<String> tokens, BatchResponse response) {
        List<String> invalidTokens = new ArrayList<>();
        List<SendResponse> responses = response.getResponses();
        for (int index = 0; index < responses.size(); index++) {
            SendResponse sendResponse = responses.get(index);
            if (!sendResponse.isSuccessful() && sendResponse.getException() != null) {
                String message = sendResponse.getException().getMessage();
                if (message != null && (message.contains("UNREGISTERED")
                        || message.contains("INVALID_ARGUMENT")
                        || message.contains("registration-token-not-registered")
                        || message.contains("invalid-registration-token"))) {
                    invalidTokens.add(tokens.get(index));
                }
            }
        }
        return invalidTokens;
    }

    private List<List<String>> partition(Collection<String> tokens, int size) {
        List<String> list = new ArrayList<>(tokens);
        List<List<String>> parts = new ArrayList<>();
        for (int index = 0; index < list.size(); index += size) {
            parts.add(list.subList(index, Math.min(index + size, list.size())));
        }
        return parts;
    }

    public record MulticastDispatchResult(int successCount, List<String> invalidTokens) {
    }
}
