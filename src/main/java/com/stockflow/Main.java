package com.stockflow;
import com.stockflow.config.Settings;import com.stockflow.db.*;import com.stockflow.http.Api;import com.stockflow.service.*;import io.javalin.Javalin;import java.sql.*;import java.util.*;import java.util.concurrent.*;
public class Main {
 public static void main(String[] args){Settings s=Settings.load();Db db=new Db(s);Migrator.run(db.source());Tx tx=new Tx(db.source());AdminBootstrap.run(s,tx);Api api=new Api(s,tx);Javalin app=Javalin.create();
  app.exception(AppException.class,(e,c)->{try{c.status(e.status()).contentType("application/json").result("{\"error\":\""+escape(e.getMessage())+"\"}");}catch(Exception ignored){}});
  app.exception(Exception.class,(e,c)->{System.err.println("Unhandled request exception: "+e);c.status(500).contentType("application/json").result("{\"error\":\"Unexpected server error\"}");});
  api.register(app);app.get("/api/v1/health/db",c->{tx.read(conn->{try(Statement st=conn.createStatement();ResultSet rs=st.executeQuery("SELECT 1")){if(!rs.next())throw new SQLException("Health check failed");}return null;});c.status(200).contentType("application/json").result("{\"status\":\"UP\",\"database\":\"UP\"}");});
  ScheduledExecutorService scheduler=Executors.newSingleThreadScheduledExecutor(r->{Thread t=new Thread(r,"stockflow-reservation-expiry");t.setDaemon(true);return t;});
  scheduler.scheduleAtFixedRate(()->{try{int n=api.orderService().expireDue();if(n>0)System.out.println("Released expired reservations: "+n);}catch(Exception e){System.err.println("Expiry task failed: "+e.getMessage());}},s.expiryPollSeconds(),s.expiryPollSeconds(),TimeUnit.SECONDS);
  app.start(s.port());Runtime.getRuntime().addShutdownHook(new Thread(()->{scheduler.shutdownNow();app.stop();db.close();}));System.out.println("StockFlow started on port "+s.port());
 }
 private static String escape(String s){return s==null?"":s.replace("\\","\\\\").replace("\"","\\\"");}
}
