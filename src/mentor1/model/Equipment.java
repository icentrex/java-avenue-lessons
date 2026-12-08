package mentor1.model;

import java.util.Objects;

public class Equipment {
    private int id;
    private String brandName;
    private int serialNumber;
    private EquipmentType equipmentType;
    private User user;

    public Equipment(int id, EquipmentType equipmentType, String brandName, int serialNumber, User user) {
        this.id = id;
        this.equipmentType = equipmentType;
        this.brandName = brandName;
        this.serialNumber = serialNumber;
        this.user = user;
    }

    public Equipment(EquipmentType equipmentType, String brandName, int serialNumber) {
        this.equipmentType = equipmentType;
        this.brandName = brandName;
        this.serialNumber = serialNumber;
        this.user = null;
    }

    public Equipment(Equipment other) {
        this.id = other.id;
        this.brandName = other.brandName;
        this.serialNumber = other.serialNumber;
        this.equipmentType = other.equipmentType;
        this.user = other.user;
    }

    public String getBrandName() {
        return this.brandName;
    }

    public int getSerialNumber() {
        return serialNumber;
    }

    public User getUser() {
        return user;
    }

    public EquipmentType getEquipmentType() {
        return equipmentType;
    }

    public int getId() {
        return id;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public void setSerialNumber(int serialNumber) {
        this.serialNumber = serialNumber;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setEquipmentType(EquipmentType equipmentType) {
        this.equipmentType = equipmentType;
    }

    @Override
    public String toString() {
        return "Equipment{" +
                "id=" + id +
                ", brandName='" + brandName + '\'' +
                ", serialNumber=" + serialNumber +
                ", equipmentType=" + equipmentType +
                ", user=" + user +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Equipment equipment = (Equipment) o;
        return id == equipment.id && serialNumber == equipment.serialNumber && Objects.equals(brandName, equipment.brandName) && Objects.equals(equipmentType, equipment.equipmentType) && Objects.equals(user, equipment.user);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, brandName, serialNumber, equipmentType, user);
    }
}