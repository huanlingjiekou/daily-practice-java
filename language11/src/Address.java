public class Address {
    private Long id;
    private String place;

    public Address() {
    }

    public Address(Long id, String place) {
        this.id = id;
        this.place = place;
    }

    /**
     * 获取
     * @return id
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置
     * @param id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取
     * @return place
     */
    public String getPlace() {
        return place;
    }

    /**
     * 设置
     * @param place
     */
    public void setPlace(String place) {
        this.place = place;
    }

    public String toString() {
        return "Address{id = " + id + ", place = " + place + "}";
    }
}
