package br.com.notehub.infra.exception;

import com.stripe.exception.StripeException;
import lombok.Getter;

import java.util.UUID;

public class CustomExceptions {

    public static abstract class BusinessException extends RuntimeException {
        public BusinessException(String message) {
            super(message);
        }
    }

    public static class CustomStripeException extends BusinessException {

        private static String customizeStripeExceptionMessage(StripeException e) {
            String code = e.getCode();
            String message = e.getMessage();
            if ("amount_too_small".equals(code)) return "Minimum value not reached.";
            if (message.contains("currency")) return "Currency not available.";
            return "Error while processing payment. Please, try again later or contact support.";
        }

        public CustomStripeException(StripeException e) {
            super(customizeStripeExceptionMessage(e));
        }

    }

    public static class InvalidSecretException extends BusinessException {
        public InvalidSecretException() {
            super("Segredo incorreto.");
        }
    }

    public static class MissingDeviceException extends BusinessException {
        public MissingDeviceException() {
            super(String.format("X-Device-Id faltando, use %s no lugar.", UUID.randomUUID()));
        }
    }

    public static class InvalidDeviceException extends BusinessException {
        public InvalidDeviceException() {
            super(String.format("X-Device-Id errado, use %s no lugar.", UUID.randomUUID()));
        }
    }

    public static class MissingRefreshToken extends BusinessException {
        public MissingRefreshToken() {
            super("X-Refresh-Token faltando.");
        }
    }

    public static class InvalidRefreshTokenException extends BusinessException {
        public InvalidRefreshTokenException() {
            super("X-Refresh-Token errado.");
        }
    }

    public static class ScopeNotAllowedException extends BusinessException {
        public ScopeNotAllowedException() {
            super("Escopo não autorizado.");
        }
    }

    public static class SamePasswordException extends BusinessException {
        public SamePasswordException() {
            super("Senha atual.");
        }
    }

    public static class SameEmailExpection extends BusinessException {
        public SameEmailExpection() {
            super("Email atual.");
        }
    }

    public static class SelfFollowException extends BusinessException {
        public SelfFollowException() {
            super("Carência é foda.");
        }
    }

    public static class AlreadyFollowingException extends BusinessException {
        public AlreadyFollowingException() {
            super("Você já segue.");
        }
    }

    public static class NotFollowingException extends BusinessException {
        public NotFollowingException() {
            super("Você já não segue.");
        }
    }

    public static class UserHasNoExternalIdentity extends BusinessException {
        public UserHasNoExternalIdentity() {
            super("Sem vínculo externo.");
        }
    }

    public static class UserBlockedException extends BusinessException {
        public UserBlockedException(String message) {
            super(message);
        }
    }

    public static class SubscriptionException extends BusinessException {
        public SubscriptionException(String message) {
            super(message);
        }
    }

    public static class MediaProcessingException extends BusinessException {
        public MediaProcessingException(String message) {
            super(message);
        }

        public MediaProcessingException(String message, Exception e) {
            super(message);
        }
    }

    @Getter
    public static class GifNotAllowedException extends BusinessException {

        private final String field;

        public GifNotAllowedException(String field, String message) {
            super(message);
            this.field = field;
        }

    }

    public static class NoteNameAlreadyExists extends BusinessException {
        public NoteNameAlreadyExists() {
            super("Nome já existe.");
        }
    }

    public static class SponsorshipAlreadyExists extends BusinessException {
        public SponsorshipAlreadyExists() {
            super("Patrocínio já existe.");
        }
    }

    public static class SponsorshipCodeNotExists extends BusinessException {
        public SponsorshipCodeNotExists() {
            super("Código não existe.");
        }
    }

    public static class ChatNotAllowedException extends BusinessException {
        public ChatNotAllowedException() {
            super("Recurso exclusivo para devs e patrocinadores.");
        }
    }

    public static class ChatQuotaExceededException extends BusinessException {
        public ChatQuotaExceededException() {
            super("Limite de conversa excedido, retorne em outro momento.");
        }
    }

    public static class ChatTooLongException extends BusinessException {
        public ChatTooLongException() {
            super("Conversa muito longa, comece uma nova.");
        }
    }

    public static class ChatUnavailableException extends BusinessException {
        public ChatUnavailableException() {
            super("Serviço indisponível, tente em instantes.");
        }
    }

    public static class ChatNoteRequiredException extends BusinessException {
        public ChatNoteRequiredException() {
            super("Anexe uma nota para perguntar sobre.");
        }
    }

}