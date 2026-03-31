import java.util.HashMap;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JwtHack {
    public static void main(String[] args) {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> map = new HashMap<>();
        map.put("userId", 1);
        
        Long l = mapper.convertValue(map.get("userId"), Long.class);
        System.out.println("Converted to: " + l.getClass().getName() + ", Value: " + l);
    }
}
