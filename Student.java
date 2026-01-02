
package joufuniversitygym;

public class Student {
    private  String id ;
    private  String name;
    private  String major;
    private  String sport;
    public Student( String  id ,String name ,String major,String sport){
        this.id =id;
        this.name = name ;
        this.major = major;
        this.sport = sport;
       
        }
         public String getId(){
            return id;
        
    }
    public String getName(){
        return name;
    }
    public String getMajor(){
        return major;
    }
    public String getSport(){
        return sport;
    }
    public String toString(){
        return "  Id :"+ id + "  "+"  Name :"+ name + "   "+ " Major:"+ major+"  "+"   "+"  Sport:"+ sport;
    }

    Object getUniversityId() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    Object getClub() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

}