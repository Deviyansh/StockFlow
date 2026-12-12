package com.stockflow.http;
import com.fasterxml.jackson.databind.ObjectMapper;import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;import com.fasterxml.jackson.databind.SerializationFeature;
import com.stockflow.config.Settings;import com.stockflow.db.Tx;import com.stockflow.domain.Role;import com.stockflow.model.*;import com.stockflow.security.Security;import com.stockflow.service.*;import io.javalin.Javalin;import io.javalin.http.Context;import java.util.*;import java.math.BigDecimal;
public class Api {
 private static final ObjectMapper JSON=new ObjectMapper().registerModule(new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
 private final AuthService authService;private final ProductService products;private final OrderService orders;private final Security security;
 public Api(Settings s,Tx tx){security=new Security(s.jwtSecret(),s.jwtMinutes());authService=new AuthService(tx,security);products=new ProductService(tx);orders=new OrderService(tx,s.reservationMinutes());}
 public OrderService orderService(){return orders;}
 public void register(Javalin app){
  app.get("/api/v1/health",c->send(c,200,Map.of("status","UP","service","stockflow")));
  app.post("/api/v1/auth/register",c->{Register b=body(c,Register.class);send(c,201,authService.register(b.name(),b.email(),b.password()));});
  app.post("/api/v1/auth/login",c->{Login b=body(c,Login.class);send(c,200,authService.login(b.email(),b.password()));});
  app.get("/api/v1/products",c->send(c,200,products.list(c.queryParam("search"),integer(c.queryParam("limit"),20),integer(c.queryParam("offset"),0))));
  app.get("/api/v1/products/{id}",c->send(c,200,products.get(uuid(c.pathParam("id")))));
  app.get("/api/v1/products/{id}/inventory",c->send(c,200,products.inventory(uuid(c.pathParam("id")))));
  app.post("/api/v1/admin/products",c->{Security.Principal p=authenticate(c);admin(p);CreateProduct b=body(c,CreateProduct.class);send(c,201,products.create(b.name(),b.description(),b.sku(),b.price(),b.initialStock()));});
  app.post("/api/v1/admin/products/{id}/inventory/adjust",c->{Security.Principal p=authenticate(c);admin(p);AdjustStock b=body(c,AdjustStock.class);products.adjust(uuid(c.pathParam("id")),b.quantity(),b.direction());send(c,200,products.inventory(uuid(c.pathParam("id"))));});
  app.post("/api/v1/orders",c->{Security.Principal p=authenticate(c);CreateOrder b=body(c,CreateOrder.class);send(c,201,orders.create(p.userId(),c.header("Idempotency-Key"),b.items()));});
  app.get("/api/v1/orders/{id}",c->{Security.Principal p=authenticate(c);send(c,200,orders.details(uuid(c.pathParam("id")),p.userId(),p.role()==Role.ADMIN));});
  app.post("/api/v1/orders/{id}/payment-simulation",c->{Security.Principal p=authenticate(c);Payment b=body(c,Payment.class);send(c,200,orders.payment(uuid(c.pathParam("id")),p.userId(),p.role()==Role.ADMIN,b.succeed(),b.paymentIdempotencyKey()));});
  app.post("/api/v1/orders/{id}/cancel",c->{Security.Principal p=authenticate(c);send(c,200,orders.cancel(uuid(c.pathParam("id")),p.userId(),p.role()==Role.ADMIN));});
 }
 private Security.Principal authenticate(Context c){String h=c.header("Authorization");if(h==null||!h.startsWith("Bearer "))throw new AppException(401,"Bearer token required");try{return security.verify(h.substring(7).trim());}catch(Exception e){throw new AppException(401,"Invalid or expired token");}}
 private void admin(Security.Principal p){if(p.role()!=Role.ADMIN)throw new AppException(403,"Administrator access required");}
 private static <T>T body(Context c,Class<T> t){try{return JSON.readValue(c.body(),t);}catch(Exception e){throw new AppException(400,"Malformed JSON request body");}}
 private static void send(Context c,int status,Object body){try{c.status(status).contentType("application/json").result(JSON.writeValueAsString(body));}catch(Exception e){throw new IllegalStateException(e);}}
 private static UUID uuid(String s){try{return UUID.fromString(s);}catch(Exception e){throw new AppException(400,"Invalid UUID");}}
 private static int integer(String s,int d){if(s==null)return d;try{return Integer.parseInt(s);}catch(Exception e){throw new AppException(400,"Invalid integer query parameter");}}
 public record Register(String name,String email,String password){} public record Login(String email,String password){}
 public record CreateProduct(String name,String description,String sku,BigDecimal price,int initialStock){}
 public record AdjustStock(int quantity,String direction){} public record CreateOrder(List<OrderLine> items){}
 public record Payment(boolean succeed,String paymentIdempotencyKey){}
}
