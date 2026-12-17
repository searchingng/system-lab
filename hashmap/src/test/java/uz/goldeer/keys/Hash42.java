package uz.goldeer.keys;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Setter
@Getter
public class Hash42 {
    int a;

    public boolean equals(Object o) {
        return o instanceof Hash42 h && h.a == this.a;
    }

    @Override
    public int hashCode(){
        return 42;
    }

    @Override
    public String toString() {
        return String.valueOf(a);
    }
}
