package nl2sql.nl2sql.connector;

import nl2sql.nl2sql.model.DatabaseType;
import org.springframework.stereotype.Component;

@Component
public class PostgresConnector extends AbstractJdbcConnector {
    @Override public boolean supports(ConnectionSpec spec) { return spec.type() == DatabaseType.POSTGRESQL; }
    @Override protected String jdbcUrl(ConnectionSpec spec) {
        return "jdbc:postgresql://" + spec.host() + ":" + spec.port() + "/" + spec.database() + "?connectTimeout=10&socketTimeout=30";
    }
}
