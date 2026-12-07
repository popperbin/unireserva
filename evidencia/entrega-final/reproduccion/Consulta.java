import java.sql.*;
import java.nio.file.*;
class Consulta {
 public static void main(String[] args) throws Exception {
  try(var c=DriverManager.getConnection(System.getenv("UNIRESERVA_DB_URL"),System.getenv("UNIRESERVA_DB_USER"),System.getenv("UNIRESERVA_DB_PASSWORD")); var s=c.createStatement()){
   for(String q:Files.readString(Path.of(args[0])).split(";")){
    if(q.isBlank())continue;
    System.out.println(q.strip());
    if(s.execute(q)){try(var r=s.getResultSet()){while(r.next()){for(int i=1;i<=r.getMetaData().getColumnCount();i++){if(i>1)System.out.print(" | ");System.out.print(r.getString(i));}System.out.println();}}}
   }
  }
 }
}
