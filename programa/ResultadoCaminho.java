import java.util.Collections;
import java.util.List;

public record ResultadoCaminho(List<String> caminho, int distanciaTotal, boolean encontrado) {

    public static ResultadoCaminho naoEncontrado() {
        return new ResultadoCaminho(Collections.emptyList(), 0, false);
    }

    public static ResultadoCaminho encontrado(List<String> caminho, int distancia) {
        return new ResultadoCaminho(caminho, distancia, true);
    }
}
