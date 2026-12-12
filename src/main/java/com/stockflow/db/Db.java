package com.stockflow.db;
import com.stockflow.config.Settings;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
public final class Db implements AutoCloseable {
 private final HikariDataSource source;
 public Db(Settings s){HikariConfig c=new HikariConfig();c.setJdbcUrl(s.url());c.setUsername(s.user());c.setPassword(s.password());c.setMaximumPoolSize(s.poolSize());c.setMinimumIdle(1);c.setPoolName("stockflow-pool");source=new HikariDataSource(c);}
 public DataSource source(){return source;} public void close(){source.close();}
}
