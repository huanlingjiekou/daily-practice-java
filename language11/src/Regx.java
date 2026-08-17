import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Regx {
//    public static void main(String []args){
//        Pattern p=Pattern.compile("\\d+");
//        Matcher m=p.matcher("100 86");
//        while (m.find()){
//            System.out.println(m.group());
//
//        }
//
//    }
//    public static void main(String []args){
//        Pattern p=Pattern.compile("\\d{4}-\\d{1,2}-\\d{1,2}\\s\\d{2}:\\d{2}:\\d{2}");
//        Matcher m=p.matcher("2024-9-9 11:00:59");
//
//        System.out.println(m.matches());
//
//
//    }
//
//    public static void main(String []args){
//        List<String> list= new ArrayList<>(List.of("english:88", " chinese  :78", "math: 98  ", "  "));
//        Pattern p=Pattern.compile("\\s+");
//        for(int i=0;i<list.size();i++){
//            String orig=list.get(i);
//            String res = orig.replaceAll("\\s+", "");
//            if(res.isEmpty()){
//                list.remove(orig);
//            }
//
//        }
//        System.out.println(list);
//    }
//public static void main(String[] args) {
//    List<String> list = Arrays.asList("english:88", " chinese  :78", "math: 98  ", "  ");
//    List<String> collect = list.stream().filter(s -> s != null && !s.isEmpty())
//            .map(s -> s.toUpperCase(Locale.ROOT))
//            .map(s -> s.replaceAll("\\s+", ""))
//            .collect(Collectors.toList());
//    System.out.println(collect);
//
//}
//public static void main(String[] args) {
//    String[] str={" hello ", "world ", " java "};
//    List<String> list = Arrays.asList(str);
//    List<String> res = list.stream().map(s -> s.toUpperCase(Locale.ROOT))
//            .map(s -> s.replaceAll("\\s+", ""))
//            .collect(Collectors.toList());
//    System.out.println(res);
//
//
//
//}
//public static void main(String[] args) {
//String str="a1b2c3d4e5";
//Pattern p=Pattern.compile("\\d+");
//    Matcher matcher = p.matcher(str);
//    StringBuilder sb=new StringBuilder();
//    while (matcher.find()){
//        sb.append(matcher.group());
//    }
//    System.out.println(sb.toString());
//
//
//
//}
//    public static void main(String[] args) {
//        List<User> list = Arrays.asList(new User("zhangsan", 1L), new User("lisi", 2L), new User("lisi", 2L));
//        list.stream().collect(Collectors.toMap(User::getId,User::getName));
//
//    }
//    public static void main(String[] args){
//        List<String> list=Arrays.asList("hello","hello "," hellow ","g o"," ",null);
//        cleanAndDeduplicate(list);
//
//    }
//	public static void cleanAndDeduplicate(List<String> list){
//		list.stream().filter(s->s!=null&&!s.isEmpty())
//                .map(s->s.trim().replaceAll("\\s+",""))
//                .collect(Collectors.toMap(s->s,s->1,Integer::sum))
//
//
//
//	}
public static void main(String[] args) {
    String password="10086,abc";
    String regex="^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).{8,16}$";
	Pattern p=Pattern.compile(regex);
    boolean matches = password.matches(regex);


}


}
