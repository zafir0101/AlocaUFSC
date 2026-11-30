package alocaufsc.technicalservices.persistence;

import alocaufsc.domain.socialsystem.Message;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositório das mensagens privadas. A coluna {@code content} é gravada cifrada com o
 * pgcrypto ({@code pgp_sym_encrypt}) e só é decifrada ({@code pgp_sym_decrypt}) dentro destas
 * consultas, de modo que o domínio nunca lida com criptografia.
 *
 * <p>Estende {@link Repository} (e não {@code CrudRepository}) de propósito: os métodos
 * genéricos {@code save}/{@code findById} leriam e gravariam o conteúdo sem cifrar.
 * Use sempre o {@link FacadeDbRest}, que fornece a chave.</p>
 */
@org.springframework.stereotype.Repository
public interface MessageRepository extends Repository<Message, String> {

    String DECRYPTED_COLUMNS = """
            id, event_id, sender_id, recipient_id,
            pgp_sym_decrypt(content, :key) AS content,
            sent_at, is_read
            """;

    @Query("SELECT " + DECRYPTED_COLUMNS + " FROM messages WHERE id = :id")
    Optional<Message> findDecryptedById(@Param("id") String id, @Param("key") String key);

    @Query("SELECT " + DECRYPTED_COLUMNS + """
            FROM messages
            WHERE sender_id = :userId OR recipient_id = :userId
            ORDER BY sent_at
            """)
    List<Message> findDecryptedByParticipant(@Param("userId") String userId, @Param("key") String key);

    @Query("SELECT " + DECRYPTED_COLUMNS + """
            FROM messages
            WHERE event_id = :eventId
              AND ((sender_id = :userId AND recipient_id = :otherId)
                OR (sender_id = :otherId AND recipient_id = :userId))
            ORDER BY sent_at
            """)
    List<Message> findDecryptedConversation(@Param("eventId") String eventId, @Param("userId") String userId,
                                            @Param("otherId") String otherId, @Param("key") String key);

    @Query("SELECT COUNT(*) FROM messages WHERE recipient_id = :userId AND is_read = false")
    long countUnreadByRecipient(@Param("userId") String userId);

    @Modifying
    @Query("""
            INSERT INTO messages (id, event_id, sender_id, recipient_id, content, sent_at, is_read)
            VALUES (:id, :eventId, :senderId, :recipientId, pgp_sym_encrypt(:content, :key), :sentAt, :read)
            """)
    void insertEncrypted(@Param("id") String id, @Param("eventId") String eventId,
                         @Param("senderId") String senderId, @Param("recipientId") String recipientId,
                         @Param("content") String content, @Param("sentAt") LocalDateTime sentAt,
                         @Param("read") boolean read, @Param("key") String key);

    /** O conteúdo de uma mensagem é imutável; apenas a confirmação de leitura muda. */
    @Modifying
    @Query("UPDATE messages SET is_read = :read WHERE id = :id")
    void updateReadStatus(@Param("id") String id, @Param("read") boolean read);
}
