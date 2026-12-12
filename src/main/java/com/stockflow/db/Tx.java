package com.stockflow.db;
import javax.sql.DataSource;import java.sql.*;
public final class Tx {
 @FunctionalInterface public interface Work<T>{T run(Connection c)throws SQLException;}
 private final DataSource ds; public Tx(DataSource ds){this.ds=ds;}
 public <T>T read(Work<T>w){try(Connection c=ds.getConnection()){return w.run(c);}catch(SQLException e){throw new DbException("Database operation failed",e);}}
 public <T>T write(Work<T>w){try(Connection c=ds.getConnection()){c.setAutoCommit(false);try{T v=w.run(c);c.commit();return v;}catch(Exception e){try{c.rollback();}catch(SQLException x){e.addSuppressed(x);}if(e instanceof RuntimeException r)throw r;throw new DbException("Transaction rolled back",e);}}catch(SQLException e){throw new DbException("Transaction failed",e);}}
}
