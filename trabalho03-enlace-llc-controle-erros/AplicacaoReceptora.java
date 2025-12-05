/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 25/05/2024
* Nome.............: AplicacaoReceptora.java
* Funcao...........: Classe que recebe a mensagem e exibe na tela.
*************************************************************** */

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

public class AplicacaoReceptora {

  /* ***************************************************************
  * Metodo: aplicacaoReceptora
  * Funcao: Recebe a mensagem e exibe na tela.
  * Parametros: String mensagem
  * Retorno: void
  *************************************************************** */
  public void aplicacaoReceptora(String mensagem) {
    Platform.runLater(() -> {
      Label rotuloDaMensagem = new Label("A mensagem recebida foi: " + mensagem);
      rotuloDaMensagem.setFont(Principal.fonteCustomizada);

      StackPane painelDaMensagem = new StackPane(rotuloDaMensagem);
      painelDaMensagem.setPadding(new Insets(10));

      painelDaMensagem.setBackground(new Background(new BackgroundFill(Color.WHITE, new CornerRadii(10), Insets.EMPTY)));
      painelDaMensagem.setMaxHeight(50);

      Polygon triangulo = new Polygon();
      triangulo.getPoints().addAll(0.0, 10.0,-20.0, -10.0,0.0, -10.0);
      triangulo.setFill(Color.WHITE);
      StackPane.setAlignment(triangulo, Pos.CENTER_LEFT);
      triangulo.setTranslateX(-10);
      triangulo.setTranslateY(-10);

      StackPane painelDoBalao = new StackPane();
      painelDoBalao.getChildren().addAll(painelDaMensagem, triangulo);

      HBox caixaDeBalao = new HBox(painelDoBalao);
      caixaDeBalao.setPadding(new Insets(10));

      caixaDeBalao.setMinWidth(100);

      caixaDeBalao.setTranslateX(500);
      caixaDeBalao.setTranslateY(Principal.baloesDeTexto.get(Principal.baloesDeTexto.size() - 1)
          .localToScene(0, Principal.baloesDeTexto.get(Principal.baloesDeTexto.size() - 1).getBoundsInLocal().getMaxY()).getY());

      Principal.baloesDeTexto.add(caixaDeBalao);

      Principal.raiz.getChildren().add(caixaDeBalao);
      caixaDeBalao.toBack();

      Principal.areaDeTextoReceber.appendText("\n\n" + "A mensagem recebida foi: " + mensagem);

      if (Principal.baloesDeTexto.get(Principal.baloesDeTexto.size() - 1)
          .localToScene(0,Principal.baloesDeTexto.get(Principal.baloesDeTexto.size() - 1).getBoundsInLocal().getMaxY()).getY() > 590) {
        for (HBox hBox : Principal.baloesDeTexto) {
          hBox.setTranslateY(hBox.getTranslateY() - 60);
        } // fim do for
      } // fim do if

      BaixarImagem imagemBaixada = new BaixarImagem();
      imagemBaixada.baixarImagem(mensagem);
    }); // fim do Platform.runLater
  } // fim do metodo aplicacaoReceptora
} // fim da classe AplicacaoReceptora