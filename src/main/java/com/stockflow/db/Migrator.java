package com.stockflow.db;
import javax.sql.DataSource;import java.sql.*;import java.nio.charset.StandardCharsets;
public final class Migrator {
 private Migrator(){}
 public static void run(DataSource ds){String p="/db/migration/V1__initial_schema.sql";try(var in=Migrator.class.getResourceAsStream(p)){if(in==null)throw new IllegalStateException("Missing migration "+p);String sql=new String(in.readAllBytes(),StandardCharsets.UTF_8);try(Connection c=ds.getConnection();Statement s=c.createStatement()){for(String statement:sql.split(";")){if(!statement.isBlank())s.execute(statement);}}}catch(Exception e){throw new IllegalStateException("Initial schema migration failed",e);}}
}
