package poo.sistemahamburgueria.jsons;

import poo.sistemahamburgueria.entidades.Usuario;
import poo.sistemahamburgueria.entidades.Administrador;
import poo.sistemahamburgueria.entidades.Colaborador;
import com.google.gson.*;
import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
 
/**
 * Utilitário responsável por toda a persistência do sistema em formato JSON.
 *
 * <p>Centraliza as operações de leitura e escrita de arquivos, garantindo
 * que todos os services utilizem a mesma instância de {@link Gson}.
 *
 * <p>Todos os métodos são {@code static} — a classe não precisa ser
 * instanciada.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class GerenciadorJson {
 
    /**
     * Instância compartilhada do Gson, configurada com pretty printing.
     */
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            // Ensina o Gson a SALVAR LocalDate como String (ex: "2023-11-25")
            .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, typeOfSrc, context) -> 
                    new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE)))
            // Ensina o Gson a CARREGAR String do JSON de volta para LocalDate
            .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, typeOfT, context) -> 
                    LocalDate.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE))
            // Ensina o Gson a SALVAR LocalTime como String (ex: "14:30:00")
            .registerTypeAdapter(LocalTime.class, (JsonSerializer<LocalTime>) (src, typeOfSrc, context) -> 
                    new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_TIME)))
            // Ensina o Gson a CARREGAR String do JSON de volta para LocalTime
            .registerTypeAdapter(LocalTime.class, (JsonDeserializer<LocalTime>) (json, typeOfT, context) -> 
                    LocalTime.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_TIME))
            .enableComplexMapKeySerialization()
            //adaptador polimorfico para usuarios
            .registerTypeAdapter(Usuario.class, (JsonDeserializer<Usuario>) (json, typeOfT, context) -> {
                // Pega o bloco de chaves { } do JSON atual
                JsonObject jsonObject = json.getAsJsonObject();
                
                // Verifica se existe o atributo "tipo" dentro desse bloco
                if (jsonObject.has("tipo")) {
                    String tipo = jsonObject.get("tipo").getAsString();
                    
                    // Toma a decisão de qual filha instanciar!
                    if (tipo.equalsIgnoreCase("Administrador")) {
                        return context.deserialize(jsonObject, Administrador.class);
                    } else if (tipo.equalsIgnoreCase("Colaborador")) {
                        return context.deserialize(jsonObject, Colaborador.class);
                    }
                }
                
                // Se o JSON não tiver o "tipo" escrito, ele joga um erro pra avisar o programador
                throw new JsonParseException("Não foi possível carregar o Usuario: atributo 'tipo' está ausente ou inválido no JSON.");
            })
            .create();
            
 
    /** Construtor privado — impede instanciação acidental. */
    private GerenciadorJson() {}
 
    /**
     * Serializa um objeto Java para JSON e o salva no arquivo indicado.
     *
     * <p>Utiliza {@code try-with-resources} para garantir que o
     * {@link FileWriter} seja fechado automaticamente, mesmo em caso
     * de exceção.
     *
     * @param objeto         objeto a serializar (pode ser uma lista, mapa etc.)
     * @param caminhoArquivo caminho relativo ou absoluto do arquivo de destino
     */
    public static void salvar(Object objeto, String caminhoArquivo) {
        criarDiretorioSeNecessario(caminhoArquivo);
        try (FileWriter writer = new FileWriter(caminhoArquivo)) {
            gson.toJson(objeto, writer);
        } catch (IOException e) {
            System.err.println("[GerenciadorJson] Erro ao salvar '"
                    + caminhoArquivo + "': " + e.getMessage());
        }
    }
 
    /**
     * Lê um arquivo JSON e o desserializa para o tipo indicado.
     *
     * <p>O parâmetro {@code tipo} é necessário por causa do <i>type erasure</i>
     * do Java: informações de tipos genéricos (ex: {@code List<Cliente>}) são
     * apagadas em tempo de execução, e o Gson precisa de um {@link Type}
     * concreto para criar os objetos corretos. Use {@link com.google.gson.reflect.TypeToken}
     * para obter o {@code Type} de coleções genéricas.
     *
     * <p>Retorna {@code null} se o arquivo não existir (primeira execução do sistema).
     *
     * @param <T>            tipo do objeto esperado
     * @param caminhoArquivo caminho do arquivo a ler
     * @param tipo           tipo de destino para desserialização
     * @return objeto desserializado, ou {@code null} se o arquivo não existir
     */
    public static <T> T carregar(String caminhoArquivo, Type tipo) {
        File arquivo = new File(caminhoArquivo);
        if (!arquivo.exists()) return null;
 
        try (FileReader reader = new FileReader(arquivo)) {
            return gson.fromJson(reader, tipo);
        } catch (IOException e) {
            System.err.println("[GerenciadorJson] Erro ao carregar '"
                    + caminhoArquivo + "': " + e.getMessage());
            return null;
        }
    }
 
    /**
     * Cria os diretórios intermediários do caminho, se ainda não existirem.
     * Evita {@link FileNotFoundException} ao salvar em pastas novas (ex: "data/").
     *
     * @param caminhoArquivo caminho completo do arquivo
     */
    private static void criarDiretorioSeNecessario(String caminhoArquivo) {
        File arquivo = new File(caminhoArquivo);
        File diretorio = arquivo.getParentFile();
        if (diretorio != null && !diretorio.exists()) {
            diretorio.mkdirs();
        }
    }
}

