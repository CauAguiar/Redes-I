/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 19/06/2024
* Nome.............: BaixarImagem.java
* Funcao...........: Classe que baixa a imagem da web.
*************************************************************** */

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

public class BaixarImagem extends Thread {
  private String mensagem;

  /* ***************************************************************
  * Metodo: run
  * Funcao: Metodo da thread que baixa a imagem da web
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public void run() {
    String[] arrayDeTexto = mensagem.split("\\s+");
    mensagem = String.join(",", arrayDeTexto);

    String urlDaImagem = null;
    try {
      urlDaImagem = getLinkDaImagem(mensagem);
    } catch (Exception e) {
      
    }

    ImageView visualizacaoDaImagem = new ImageView();
    visualizacaoDaImagem.setPreserveRatio(true);

    try {
      byte[] dadosDaImagem = baixarDadosDaImagem(urlDaImagem);
      Image imagem = new Image(new ByteArrayInputStream(dadosDaImagem));
      visualizacaoDaImagem.setImage(imagem);

      // Criar um balao de texto para conter a imagem
      StackPane painelDaMensagem4 = new StackPane();
      painelDaMensagem4.getChildren().add(visualizacaoDaImagem);
      painelDaMensagem4.setPadding(new Insets(10));

      painelDaMensagem4.setBackground(
          new Background(new BackgroundFill(Color.WHITE, new CornerRadii(10), Insets.EMPTY)));
      painelDaMensagem4.setMaxHeight(50);

      Polygon triangulo4 = new Polygon();
      triangulo4.getPoints().addAll(0.0, 10.0, -20.0, -10.0, 0.0, -10.0);
      triangulo4.setFill(Color.WHITE);
      StackPane.setAlignment(triangulo4, Pos.CENTER_LEFT);
      triangulo4.setTranslateX(-10);

      StackPane painelDoBalao4 = new StackPane();
      painelDoBalao4.getChildren().addAll(painelDaMensagem4, triangulo4);

      // Criar um HBox para conter o balao
      HBox caixaDeBalao4 = new HBox(painelDoBalao4);
      caixaDeBalao4.setPadding(new Insets(10));

      caixaDeBalao4.setMinWidth(100);

      caixaDeBalao4.setTranslateX(500);

      caixaDeBalao4.setTranslateY(
          Principal.baloesDeTexto.get(Principal.baloesDeTexto.size() - 1).getTranslateY() + 50);

      Principal.baloesDeTexto.add(caixaDeBalao4);

      visualizacaoDaImagem.setFitWidth(300);
      visualizacaoDaImagem.setFitHeight(300);

      while (Principal.baloesDeTexto.get(Principal.baloesDeTexto.size() - 1)
          .localToScene(0, Principal.baloesDeTexto.get(Principal.baloesDeTexto.size() - 1)
          .getBoundsInLocal().getMaxY()).getY() > 600) {
        for (HBox balao : Principal.baloesDeTexto) {
          Platform.runLater(() -> {
            double x = balao.getTranslateY() - 50;
            balao.setTranslateY(x);

            if (x < -200) {
              Principal.raiz.getChildren().remove(balao);
            } // fim do if
          }); // fim do runLater
        } // fim do for
        Thread.sleep(10);
      } // fim do while

      Platform.runLater(() -> {
        Principal.raiz.getChildren().add(caixaDeBalao4);
        caixaDeBalao4.toBack();
        triangulo4.setTranslateY(-visualizacaoDaImagem.getBoundsInParent().getHeight() / 2);
        Principal.entradaDeTexto.setDisable(false);
      }); // fim do runLater

    } catch (IOException e) {
      
    } catch (InterruptedException e) {
      
    } // fim do try/catch
  } // fim do metodo run

  /* ***************************************************************
  * Metodo: baixarDadosDaImagem
  * Funcao: Metodo que baixa os dados da imagem da web
  * Parametros: String imageUrl
  * Retorno: byte[]
  *************************************************************** */
  private byte[] baixarDadosDaImagem(String imageUrl) throws IOException {
    String caminhoLocalDaImagem = "img/wifi.png";
    URL url = new URL(imageUrl);

    // Configurar conexao e tempo limite
    HttpURLConnection coneccao = (HttpURLConnection) url.openConnection();
    coneccao.setConnectTimeout(5000);
    coneccao.setReadTimeout(5000);

    ByteArrayOutputStream fluxoDeSaida = new ByteArrayOutputStream();
    try (InputStream in = coneccao.getInputStream()) {
      byte[] buffer = new byte[1024];
      int bytesLer;
      while ((bytesLer = in.read(buffer)) != -1) {
        fluxoDeSaida.write(buffer, 0, bytesLer);
      } // fim do while
    } catch (Exception e) {
      System.err.println("Erro ao baixar a imagem da web");

      try (InputStream entrada = new FileInputStream(new File(caminhoLocalDaImagem))) {
        byte[] buffer = new byte[1024];
        int bytesLer;
        while ((bytesLer = entrada.read(buffer)) != -1) {
          fluxoDeSaida.write(buffer, 0, bytesLer);
        } // fim do while
      } // fim do try/catch
    } // fim do try/catch
    return fluxoDeSaida.toByteArray();
  } // fim do metodo baixarDadosDaImagem

  /* ***************************************************************
  * Metodo: getLinkDaImagem
  * Funcao: Metodo que obtem a URL da imagem
  * Parametros: String query
  * Retorno: String
  *************************************************************** */
  public static String getLinkDaImagem(String query) throws Exception {
    try {
      String urlString = "https://api.unsplash.com/photos/random"
          + "?client_id=TOKEN" + "&query=" + query
          + "&lang=pt";
      URL url = new URL(urlString);

      HttpURLConnection coneccao = (HttpURLConnection) url.openConnection();
      coneccao.setRequestMethod("GET");
      coneccao.setConnectTimeout(5000);
      coneccao.setReadTimeout(5000);

      int codigoResposta = coneccao.getResponseCode();
      if (codigoResposta != 200) {
        throw new RuntimeException("Unsplash API falhou: " + codigoResposta);
      } // fim do if

      BufferedReader leitor =
          new BufferedReader(new InputStreamReader(coneccao.getInputStream()));
      StringBuilder resposta = new StringBuilder();
      String linha;
      while ((linha = leitor.readLine()) != null) {
        resposta.append(linha);
      } // fim do while
      leitor.close();

      return extrairLink(resposta.toString());

    } catch (Exception e) {
      //
      return "https://www.google.com"; 
    } // fim do try/catch
  } // fim do metodo getLinkDaImagem  

  /* ***************************************************************
  * Metodo: extrairLink
  * Funcao: Metodo que extrai o link da imagem
  * Parametros: String resposta
  * Retorno: String
  *************************************************************** */
  private static String extrairLink(String resposta) {
    int inicio = resposta.indexOf("\"small\":\"") + "\"small\":\"".length();
    int fim = resposta.indexOf("\"", inicio);
    return resposta.substring(inicio, fim);
  } // fim do metodo extrairLink

  /* ***************************************************************
  * Metodo: baixarImagem
  * Funcao: Metodo que incia a thread para baixar a imagem
  * Parametros: String texto
  * Retorno: void
  *************************************************************** */
  public void baixarImagem(String texto) {
    mensagem = texto;
    start();
  } // fim do metodo baixarImagem
} // fim da classe BaixarImagem
