import java.util.Optional;

public class OptionalPractice {
    public static void main(String[] args) {
        Optional<User> op=Optional.ofNullable(getUser());
        Address address1 = op.map(User::getAddress).filter(address -> address.getPlace() != null).orElse(new Address(1L, ""));


    }
    public static User getUser(){
        return new User(null,null,null);
    }
}
