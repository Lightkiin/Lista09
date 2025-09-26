package com.example.demo.service;

import com.example.demo.dto.CarResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class FipeService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String baseUrl = "https://parallelum.com.br/fipe/api/v1/carros";

    public CarResponse buscarValorTabelaFipe(String marcaNome, String modeloNome, int ano) {
        // 1. Buscar código da marca
        String marcasUrl = baseUrl + "/marcas";
        List<Map<String, Object>> marcas = restTemplate.exchange(marcasUrl, HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {}).getBody();

        Map<String, Object> marcaEncontrada = marcas.stream()
                .filter(m -> m.get("nome").toString().equalsIgnoreCase(marcaNome))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Marca não encontrada"));

        String codigoMarca = marcaEncontrada.get("codigo").toString();

        // 2. Buscar modelos da marca
        String modelosUrl = baseUrl + "/marcas/" + codigoMarca + "/modelos";
        Map<String, Object> modelosResponse = restTemplate.getForObject(modelosUrl, Map.class);

        List<Map<String, Object>> modelos = (List<Map<String, Object>>) modelosResponse.get("modelos");

        Map<String, Object> modeloEncontrado = modelos.stream()
                .filter(m -> m.get("nome").toString().equalsIgnoreCase(modeloNome))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Modelo não encontrado"));

        String codigoModelo = modeloEncontrado.get("codigo").toString();

        // 3. Buscar anos do modelo
        String anosUrl = baseUrl + "/marcas/" + codigoMarca + "/modelos/" + codigoModelo + "/anos";
        List<Map<String, Object>> anos = restTemplate.exchange(anosUrl, HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {}).getBody();

        Map<String, Object> anoEncontrado = anos.stream()
                .filter(a -> a.get("nome").toString().startsWith(String.valueOf(ano)))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Ano não encontrado"));

        String codigoAno = anoEncontrado.get("codigo").toString();

        // 4. Buscar valor do veículo
        String valorUrl = baseUrl + "/marcas/" + codigoMarca + "/modelos/" + codigoModelo + "/anos/" + codigoAno;
        Map<String, Object> valorResponse = restTemplate.getForObject(valorUrl, Map.class);

        String valorStr = valorResponse.get("Valor").toString()
                .replace("R$", "")
                .replace(".", "")
                .replace(",", ".")
                .trim();

        double valor = Double.parseDouble(valorStr);
        String mes = valorResponse.get("MesReferencia").toString();

        return new CarResponse(valor, mes);
    }
}
