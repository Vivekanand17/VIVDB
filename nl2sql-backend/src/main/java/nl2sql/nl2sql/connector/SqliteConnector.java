package nl2sql.nl2sql.connector;

import nl2sql.nl2sql.model.DatabaseType;
import org.springframework.stereotype.Component;

@Component
public class SqliteConnector extends AbstractJdbcConnector {
    @Override public boolean supports(ConnectionSpec spec) { return spec.type() == DatabaseType.SQLITE; }
    @Override protected String jdbcUrl(ConnectionSpec spec) { return "jdbc:sqlite:" + spec.database(); }
}
