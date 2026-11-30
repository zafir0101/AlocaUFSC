package alocaufsc.domain.entities;

import alocaufsc.domain.MarkableAsOld;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@Table("users")
public class User implements Persistable<String>, MarkableAsOld {
    @Transient
    private boolean isNew = true;

    @Id
    private String id;

    private String fullName;
    private String email;
    private String password;
    private Entity entity;
    private String role;

    public User(String id, String fullName, String email, String password, Entity entity, String role) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.entity = entity;
        this.role = role;
        this.isNew = true;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    @Override
    public void markAsOld() {
        isNew = false;
    }
}