import java.util.*;

public class Dijkstra {

    public ResultadoCaminho calcularMenorCaminho(Map<String, Map<String, Integer>> grafo, String origem, String destino) {
        if (grafo == null || grafo.isEmpty()) {
            return ResultadoCaminho.naoEncontrado();
        }
        if (!grafo.containsKey(origem) || !grafo.containsKey(destino)) {
            return ResultadoCaminho.naoEncontrado();
        }

        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        Set<String> visitados = new HashSet<>();

        for (String no : grafo.keySet()) {
            dist.put(no, Integer.MAX_VALUE / 2);
        }
        dist.put(origem, 0);

        PriorityQueue<String> fila = new PriorityQueue<>(Comparator.comparingInt(dist::get));
        fila.add(origem);

        while (!fila.isEmpty()) {
            String atual = fila.poll();
            if (!visitados.add(atual)) continue;
            if (atual.equals(destino)) break;

            Map<String, Integer> vizinhos = grafo.getOrDefault(atual, Collections.emptyMap());
            for (Map.Entry<String, Integer> ent : vizinhos.entrySet()) {
                String v = ent.getKey();
                int peso = ent.getValue();
                if (peso < 0) continue;
                int novaDist = dist.get(atual) + peso;
                if (novaDist < dist.getOrDefault(v, Integer.MAX_VALUE / 2)) {
                    dist.put(v, novaDist);
                    prev.put(v, atual);
                    fila.add(v);
                }
            }
        }

        if (!prev.containsKey(destino) && !origem.equals(destino)) {
            return ResultadoCaminho.naoEncontrado();
        }

        List<String> caminho = new ArrayList<>();
        String passo = destino;
        caminho.add(passo);
        while (prev.containsKey(passo)) {
            passo = prev.get(passo);
            caminho.add(passo);
        }
        Collections.reverse(caminho);
        int distancia = dist.getOrDefault(destino, Integer.MAX_VALUE / 2);
        if (distancia >= Integer.MAX_VALUE / 4) {
            return ResultadoCaminho.naoEncontrado();
        }
        return ResultadoCaminho.encontrado(caminho, distancia);
    }
}
