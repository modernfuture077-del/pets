package pets;

public enum PetType {
    NONE("Без питомца", 0xFFFFFF),
    DOG("Собака", 0xB9844C),
    CAT("Кот", 0xE8923A),
    PIG("Свинка", 0xF2A0A6),
    HORSE("Лошадь", 0x8B5A2B),
    TURTLE("Черепашка", 0x4FA64F),
    GUINEA_PIG("Морская свинка", 0xD08A45),
    DONKEY("Ослик", 0x8D857C);

    public final String title;
    public final int defaultColor;

    PetType(String title, int defaultColor) {
        this.title = title;
        this.defaultColor = defaultColor;
    }
}
