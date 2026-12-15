package uz.goldeer.keys;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Color {
    private int a;

    public Color(int a) {
        this.a = a;
    }

    @Override
    public String toString() {
        return "Color(" + a + ")";
    }
}
