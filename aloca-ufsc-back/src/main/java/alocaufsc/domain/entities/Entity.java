package alocaufsc.domain.entities;

/**
 * <p>>A constante de uma entidade representa a posição do bit da mask utilizada no banco.
 * Por exemplo: um venue acessível para estudantes e professores terá sua mask = 0011.</p>
 * <p><b>Atencão:</b> A ordem do enum altera como os valores são modelados na base de dados,
 * a ordenação correta é: {@code STUDENT}, {@code PROFESSOR}, {@code ORGANIZATION} e {@code MANAGER}.</p>
 * <p>Veja os conversores {@code EntitySetToIntegerConverter} e {@code IntegerToEntitySetConverter}
 * em {@link alocaufsc.technicalservices.persistence.JdbcConfig} para entender a implementação.</p>
*/
public enum Entity {
    STUDENT,
    PROFESSOR,
    ORGANIZATION,
    MANAGER,
}
