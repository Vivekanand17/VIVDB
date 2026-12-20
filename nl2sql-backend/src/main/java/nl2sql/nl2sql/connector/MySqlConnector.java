package nl2sql.nl2sql.connector;

import nl2sql.nl2sql.model.DatabaseType;
import org.springframework.stereotype.Component;

@Component
public class MySqlConnector extends AbstractJdbcConnector {
    @Override public boolean supports(ConnectionSpec spec) { return spec.type() == DatabaseType.MYSQL; }
    @Override protected String jdbcUrl(ConnectionSpec spec) {
        return "jdbc:mysql://" + spec.host() + ":" + spec.port() + "/" + spec.database()
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&connectTimeout=10000&socketTimeout=30000";
    }
}
