package com.stockflow.service;
import com.stockflow.db.Tx;import com.stockflow.domain.Role;import com.stockflow.security.Security;import java.sql.*;import java.util.*;
public class AuthService {
 private final Tx tx;private final Security security;public AuthService(Tx tx,Security security){this.tx=tx;this.security=security;}
 public Map<String,Object> register(String name,String email,String password){
  if(name==null||name.isBlank()||name.length()>100)throw new AppException(400,"Valid name is required");
  if(email==null||!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))throw new AppException(400,"Valid email is required");
  if(password==null||password.length()<10||password.length()>72)throw new AppException(400,"Password must be 10-72 characters");
  UUID id=UUID.randomUUID();String e=email.trim().toLowerCase();
  try{tx.write(c->{try(PreparedStatement p=c.prepareStatement("INSERT INTO users(id,name,email,password_hash,role) VALUES(?,?,?,?,'CUSTOMER')")){p.setObject(1,id);p.setString(2,name.trim());p.setString(3,e);p.setString(4,Security.hash(password));p.executeUpdate();}return null;});}
  catch(RuntimeException ex){if(ex.getCause() instanceof SQLException se&&"23505".equals(se.getSQLState()))throw new AppException(409,"Email already registered");throw ex;}
  return token(id,name.trim(),e,Role.CUSTOMER);
 }
 public Map<String,Object> login(String email,String password){if(email==null||password==null)throw new AppException(400,"Email and password are required");return tx.read(c->{try(PreparedStatement p=c.prepareStatement("SELECT id,name,email,password_hash,role FROM users WHERE email=?")){p.setString(1,email.trim().toLowerCase());try(ResultSet r=p.executeQuery()){if(!r.next()||!Security.matches(password,r.getString("password_hash")))throw new AppException(401,"Invalid email or password");return token(r.getObject("id",UUID.class),r.getString("name"),r.getString("email"),Role.valueOf(r.getString("role")));}}});}
 private Map<String,Object> token(UUID id,String name,String email,Role role){return Map.of("accessToken",security.issue(id,role),"tokenType","Bearer","user",Map.of("id",id,"name",name,"email",email,"role",role));}
}
