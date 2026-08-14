import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class BigDecimalPractice {
    public static void main(String[] args){
        BigDecimal bd=new BigDecimal("0.01");
        BigDecimal add = bd.add(new BigDecimal("0.1"));
        System.out.println(add.toPlainString());
        long di= 3;
        BigDecimal bdi= new BigDecimal(Long.valueOf(3).toString());
        BigDecimal res = bdi.divide(add, RoundingMode.HALF_UP);
        System.out.println(res.toPlainString());




    }
}
