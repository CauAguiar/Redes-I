/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 05/05/2024
* Nome.............: AnimacaoFluxoDeBits.java
* Funcao...........: Classe que anima o fluxo de bits.
*************************************************************** */

import java.util.ArrayList;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.util.Duration;

public class AnimacaoFluxoDeBits {
  private static String SEQUENCIA_DE_BITS_ESTATICO; // Sequencia de bits
  private static String SEQUENCIA_DE_BITS; // Sequencia de bits
  private static ArrayList<Line> linhasDeBits = new ArrayList<>();
  private static Pane painelDeBits;
  private static Timeline linhaDoTempo;
  private static int ultimoBit = 0;
  private static double tamanhoBits; // +5 por causa das linhas constantes da frente
  private static int ultimoBitASair = -1;
  private static int posicao = 32;
  private static int contar32Bits = 0;
  private static int bitContar;
  private static int contador = 1;
  private static int contarBits = 0;

  public AnimacaoFluxoDeBits() {
    painelDeBits = new Pane();
    painelDeBits.setPrefSize(500, 140);
    painelDeBits.setStyle("-fx-background-color: gray");
    painelDeBits.setLayoutX(0);
    painelDeBits.setLayoutY(560);
    Principal.raiz.getChildren().add(painelDeBits);

    Line vertical1 = new Line(100, 0, 100, 140);
    vertical1.setStroke(Color.BLACK);
    vertical1.setStrokeWidth(2);
    painelDeBits.getChildren().add(vertical1);

    Line vertical2 = new Line(200, 0, 200, 140);
    vertical2.setStroke(Color.BLACK);
    vertical2.setStrokeWidth(2);
    painelDeBits.getChildren().add(vertical2);

    Line vertical3 = new Line(300, 0, 300, 140);
    vertical3.setStroke(Color.BLACK);
    vertical3.setStrokeWidth(2);
    painelDeBits.getChildren().add(vertical3);

    Line vertical4 = new Line(400, 0, 400, 140);
    vertical4.setStroke(Color.BLACK);
    vertical4.setStrokeWidth(2);
    painelDeBits.getChildren().add(vertical4);

    Line divisao = new Line(0, 72.5, 500, 72.5);
    divisao.setStroke(Color.BEIGE);
    divisao.setStrokeWidth(5);
    painelDeBits.getChildren().add(divisao);
  } // fim do construtor

  /* ***************************************************************
  * Metodo: criarConstantes
  * Funcao: Cria as linhas constantes que representam os bits.
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  private static void criarConstantes() {
    Platform.runLater(() -> {
      Line constante = new Line(0, 120, 100, 120);
      constante.setStroke(Color.RED);
      constante.setStrokeWidth(5);
      painelDeBits.getChildren().add(constante);
      linhasDeBits.add(constante);

      Line constante2 = new Line(100, 120, 200, 120);
      constante2.setStroke(Color.RED);
      constante2.setStrokeWidth(5);
      painelDeBits.getChildren().add(constante2);
      linhasDeBits.add(constante2);

      Line constante3 = new Line(200, 120, 300, 120);
      constante3.setStroke(Color.RED);
      constante3.setStrokeWidth(5);
      painelDeBits.getChildren().add(constante3);
      linhasDeBits.add(constante3);

      Line constante4 = new Line(300, 120, 400, 120);
      constante4.setStroke(Color.RED);
      constante4.setStrokeWidth(5);
      painelDeBits.getChildren().add(constante4);
      linhasDeBits.add(constante4);

      Line constante5 = new Line(400, 120, 500, 120);
      constante5.setStroke(Color.RED);
      constante5.setStrokeWidth(5);
      painelDeBits.getChildren().add(constante5);
      linhasDeBits.add(constante5);
    }); // fim do Platform.runLater
  } // fim do metodo criarConstantes

  /* ***************************************************************
  * Metodo: deslocarBitsBinario
  * Funcao: Desloca os bits no painel de bits.
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  private static void deslocarBitsBinario() {
    for (int i = 0; i < linhasDeBits.size(); i++) {
      double inicioX = linhasDeBits.get(i).getStartX() + 100;
      if (inicioX >= 500) {
        if (!(linhasDeBits.get(i).getStartY() == 20 && linhasDeBits.get(i).getEndY() == 120)) {
          tamanhoBits--;

          if (SEQUENCIA_DE_BITS_ESTATICO.length() > tamanhoBits) {
            if (linhasDeBits.get(i).getStartY() == 20) {
              if (posicao == 0) {
                contar32Bits++;
                posicao = 32;
                contador = 1;
              } // fim do if
              bitContar = ManipularBits
                  .posicaoByteEsquerdo(MeioDeComunicacao.fluxoBrutoDeBitsPontoA[contar32Bits]);
              MeioDeComunicacao.fluxoBrutoDeBitsPontoB[contar32Bits] = ManipularBits.adicionarBit1(
                  MeioDeComunicacao.fluxoBrutoDeBitsPontoB[contar32Bits],
                  (bitContar * 8) - contador);
              contador++;

              posicao--;
              Platform.runLater(() -> {
                Principal.areaDeTextoReceber.appendText("1");
              }); // fim do Platform.runLater

              if (posicao % 8 == 0) {
                Platform.runLater(() -> {
                  Principal.areaDeTextoReceber.appendText(" ");
                }); // fim do Platform.runLater
              } // fim do if

            } else {
              if (posicao == 0) {
                contar32Bits++;
                posicao = 32;
                contador = 1;
              } // fim do if

              contador++;
              posicao--;

              Platform.runLater(() -> {
                Principal.areaDeTextoReceber.appendText("0");
              }); // fim do Platform.runLater
 
              if (posicao % 8 == 0) {
                Platform.runLater(() -> {
                  Principal.areaDeTextoReceber.appendText(" ");
                }); // fim do Platform.runLater
              } // fim do if
            } // fim do else
          } // fim do if
        } // fim do if
        painelDeBits.getChildren().remove(linhasDeBits.get(i));
        linhasDeBits.remove(i);
        i--;
        if (linhasDeBits.isEmpty() || tamanhoBits == 0) {
          linhaDoTempo.stop();
          posicao = 32;
          contar32Bits = 0;
          contador = 1;
          if (MeioDeComunicacao.semaforoTransmissao.getQueueLength() == 1) {
            MeioDeComunicacao.semaforoTransmissao.release();
          } // fim do if
          ultimoBit = 0;
        } // fim do if
      } else {
        linhasDeBits.get(i).setStartX(inicioX);
        linhasDeBits.get(i).setEndX(linhasDeBits.get(i).getEndX() + 100);
      } // fim do else
    } // fim do for

    if (!SEQUENCIA_DE_BITS.isEmpty()) {
      int bit = Character.getNumericValue(SEQUENCIA_DE_BITS.charAt(0));

      if (ultimoBit == 0 && bit == 1) {
        Line novoBit = new Line(100, 20, 100, 120);
        novoBit.setStroke(Color.GREEN);
        novoBit.setStrokeWidth(5);
        linhasDeBits.add(novoBit);
        painelDeBits.getChildren().add(novoBit);
      } else if (ultimoBit == 1 && bit == 0) {
        Line novoBit = new Line(100, 20, 100, 120);
        novoBit.setStroke(Color.GREEN);
        novoBit.setStrokeWidth(5);
        linhasDeBits.add(novoBit);
        painelDeBits.getChildren().add(novoBit);
      } // fim do else

      ultimoBit = bit;
      SEQUENCIA_DE_BITS = SEQUENCIA_DE_BITS.substring(1);

      if (bit == 1) {
        Line novoBit = new Line(0, 20, 100, 20);
        novoBit.setStroke(Color.GREEN);
        novoBit.setStrokeWidth(5);
        linhasDeBits.add(novoBit);
        painelDeBits.getChildren().add(novoBit);
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar.appendText("1");
        }); // fim do Platform.runLater
        contarBits++;

        if (contarBits % 8 == 0) {
          Platform.runLater(() -> {
            Principal.areaDeTextoEnviar.appendText(" ");
          }); // fim do Platform.runLater
        } // fim do if
      } else {
        Line novoBit = new Line(0, 120, 100, 120);
        novoBit.setStroke(Color.GREEN);
        novoBit.setStrokeWidth(5);
        linhasDeBits.add(novoBit);
        painelDeBits.getChildren().add(novoBit);
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar.appendText("0");
        }); // fim do Platform.runLater

        contarBits++;

        if (contarBits % 8 == 0) {
          Platform.runLater(() -> {
            Principal.areaDeTextoEnviar.appendText(" ");
          }); // fim do Platform.runLater
        } // fim do if  
      } // fim do else
    } else {
      if (ultimoBit == 1) {
        Line novoBit = new Line(100, 20, 100, 120);
        novoBit.setStroke(Color.GREEN);
        novoBit.setStrokeWidth(5);
        linhasDeBits.add(novoBit);
        painelDeBits.getChildren().add(novoBit);
        ultimoBit = -1;
      } // fim do if

      Line constante = new Line(0, 120, 100, 120);
      constante.setStroke(Color.RED);
      constante.setStrokeWidth(5);
      painelDeBits.getChildren().add(constante);
      linhasDeBits.add(constante);
    } // fim do else
  } // fim do metodo deslocarBitsBinario

  /* ***************************************************************
  * Metodo: deslocarBitsManchester
  * Funcao: Desloca os bits no painel de bits.
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  private static void deslocarBitsManchester() {
    for (int i = 0; i < linhasDeBits.size(); i++) {
      double inicioX = linhasDeBits.get(i).getStartX() + 100;
      if (inicioX >= 500) {
        if (!(linhasDeBits.get(i).getStartY() == 20 && linhasDeBits.get(i).getEndY() == 120)) {
          tamanhoBits--;

          if (SEQUENCIA_DE_BITS_ESTATICO.length() > tamanhoBits) {
            if (linhasDeBits.get(i).getStartY() == 120) {
              if (ultimoBitASair == 1) {
                ultimoBitASair = -1;

                if (posicao == 0) {
                  contar32Bits++;
                  posicao = 32;
                  contador = 1;
                } // fim do if

                bitContar = ManipularBits
                    .posicaoByteEsquerdo(MeioDeComunicacao.fluxoBrutoDeBitsPontoA[contar32Bits]);
                MeioDeComunicacao.fluxoBrutoDeBitsPontoB[contar32Bits] = ManipularBits
                    .adicionarBit1(MeioDeComunicacao.fluxoBrutoDeBitsPontoB[contar32Bits],
                        (bitContar * 8) - contador);
                contador++;
                MeioDeComunicacao.fluxoBrutoDeBitsPontoB[contar32Bits] = ManipularBits
                    .adicionarBit0(MeioDeComunicacao.fluxoBrutoDeBitsPontoB[contar32Bits],
                        (bitContar * 8) - contador);
                contador++;
                posicao = posicao - 2;

                Platform.runLater(() -> {
                  Principal.areaDeTextoReceber.appendText("1");
                  Principal.areaDeTextoReceber.appendText("0");
                }); // fim do Platform.runLater

                if (posicao % 8 == 0) {
                  Platform.runLater(() -> {
                    Principal.areaDeTextoReceber.appendText(" ");
                  }); // fim do Platform.runLater
                } // fim do if
              } else {
                ultimoBitASair = 0;
              } // fim do else
            } else if (linhasDeBits.get(i).getStartY() == 20) {
              if (ultimoBitASair == 0) {
                ultimoBitASair = -1;

                if (posicao == 0) {
                  contar32Bits++;
                  posicao = 32;
                  contador = 1;
                } // fim do if

                bitContar = ManipularBits
                    .posicaoByteEsquerdo(MeioDeComunicacao.fluxoBrutoDeBitsPontoA[contar32Bits]);
                MeioDeComunicacao.fluxoBrutoDeBitsPontoB[contar32Bits] = ManipularBits
                    .adicionarBit0(MeioDeComunicacao.fluxoBrutoDeBitsPontoB[contar32Bits],
                        (bitContar * 8) - contador);
                contador++;
                MeioDeComunicacao.fluxoBrutoDeBitsPontoB[contar32Bits] = ManipularBits
                    .adicionarBit1(MeioDeComunicacao.fluxoBrutoDeBitsPontoB[contar32Bits],
                        (bitContar * 8) - contador);
                contador++;
                posicao = posicao - 2;

                Platform.runLater(() -> {
                  Principal.areaDeTextoReceber.appendText("0");
                  Principal.areaDeTextoReceber.appendText("1");
                }); // fim do Platform.runLater 
                if (posicao % 8 == 0) {
                  Platform.runLater(() -> {
                    Principal.areaDeTextoReceber.appendText(" ");
                  }); // fim do Platform.runLater
                } // fim do if
              } else if (ultimoBitASair == 1){ 
                ultimoBitASair = -1;

                if (posicao == 0) {
                  contar32Bits++;
                  posicao = 32;
                  contador = 1;
                } // fim do if

                bitContar = ManipularBits
                    .posicaoByteEsquerdo(MeioDeComunicacao.fluxoBrutoDeBitsPontoA[contar32Bits]);
                MeioDeComunicacao.fluxoBrutoDeBitsPontoB[contar32Bits] = ManipularBits
                    .adicionarBit1(MeioDeComunicacao.fluxoBrutoDeBitsPontoB[contar32Bits],
                        (bitContar * 8) - contador);
                contador++;
                MeioDeComunicacao.fluxoBrutoDeBitsPontoB[contar32Bits] = ManipularBits
                    .adicionarBit1(MeioDeComunicacao.fluxoBrutoDeBitsPontoB[contar32Bits],
                        (bitContar * 8) - contador);
                contador++;
                posicao = posicao - 2;

                Platform.runLater(() -> {
                  Principal.areaDeTextoReceber.appendText("1");
                  Principal.areaDeTextoReceber.appendText("1");
                }); // fim do Platform.runLater
                if (posicao % 8 == 0) {
                  Platform.runLater(() -> {
                    Principal.areaDeTextoReceber.appendText(" ");
                  }); // fim do Platform.runLater
                } // fim do if
            
              } else {
                ultimoBitASair = 1;
              } // fim do else
            } // fim do else if
          } // fim do if
        } // fim do if
        painelDeBits.getChildren().remove(linhasDeBits.get(i));
        linhasDeBits.remove(i);
        i--;
        if (tamanhoBits == 0) {
          linhaDoTempo.stop();
          posicao = 32;
          contar32Bits = 0;
          contador = 1;
          ultimoBit = 0;
          if (MeioDeComunicacao.semaforoTransmissao.getQueueLength() == 1) {
            MeioDeComunicacao.semaforoTransmissao.release();
          } // fim do if
        } // fim do if
      } else {
        linhasDeBits.get(i).setStartX(inicioX);
        linhasDeBits.get(i).setEndX(linhasDeBits.get(i).getEndX() + 100);
      } // fim do else
    } // fim do for

    if (!SEQUENCIA_DE_BITS.isEmpty()) {
      String stringDeBits = "" + SEQUENCIA_DE_BITS.charAt(0) + SEQUENCIA_DE_BITS.charAt(1);

      if (stringDeBits.equals("01")) {
        Line novoBit = new Line(50, 20, 50, 120);
        novoBit.setStroke(Color.GREEN);
        novoBit.setStrokeWidth(5);
        linhasDeBits.add(novoBit);
        painelDeBits.getChildren().add(novoBit);
      } else if (stringDeBits.equals("10")) {
        Line novoBit = new Line(50, 20, 50, 120);
        novoBit.setStroke(Color.GREEN);
        novoBit.setStrokeWidth(5);
        linhasDeBits.add(novoBit);
        painelDeBits.getChildren().add(novoBit);
      } // fim do else

      if (ultimoBit == 0 && stringDeBits.equals("10")) {
        Line novoBit = new Line(100, 20, 100, 120);
        novoBit.setStroke(Color.GREEN);
        novoBit.setStrokeWidth(5);
        linhasDeBits.add(novoBit);
        painelDeBits.getChildren().add(novoBit);
      } else if (ultimoBit == 1 && stringDeBits.equals("01")) {
        Line novoBit = new Line(100, 20, 100, 120);
        novoBit.setStroke(Color.GREEN);
        novoBit.setStrokeWidth(5);
        linhasDeBits.add(novoBit);
        painelDeBits.getChildren().add(novoBit);
      } else if (ultimoBit == 0 && stringDeBits.equals("11")) {
        Line novoBit = new Line(100, 20, 100, 120);
        novoBit.setStroke(Color.GREEN);
        novoBit.setStrokeWidth(5);
        linhasDeBits.add(novoBit);
        painelDeBits.getChildren().add(novoBit);
      } // fim do else

      SEQUENCIA_DE_BITS = SEQUENCIA_DE_BITS.substring(2);

      if (stringDeBits.equals("01")) {
        Line novoBit2 = new Line(50, 120, 100, 120);
        novoBit2.setStroke(Color.GREEN);
        novoBit2.setStrokeWidth(5);
        linhasDeBits.add(novoBit2);
        painelDeBits.getChildren().add(novoBit2);

        Line novoBit = new Line(0, 20, 50, 20);
        novoBit.setStroke(Color.GREEN);
        novoBit.setStrokeWidth(5);
        linhasDeBits.add(novoBit);
        painelDeBits.getChildren().add(novoBit);
        ultimoBit = 1;

        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar.appendText("01");
        }); // fim do Platform.runLater
        contarBits = contarBits + 2;

        if (contarBits % 8 == 0) {
          Platform.runLater(() -> {
            Principal.areaDeTextoEnviar.appendText(" ");
          }); // fim do Platform.runLater
        } // fim do if
      } else if (stringDeBits.equals("10")) {
        Line novoBit2 = new Line(50, 20, 100, 20);
        novoBit2.setStroke(Color.GREEN);
        novoBit2.setStrokeWidth(5);
        linhasDeBits.add(novoBit2);
        painelDeBits.getChildren().add(novoBit2);

        Line novoBit = new Line(0, 120, 50, 120);
        novoBit.setStroke(Color.GREEN);
        novoBit.setStrokeWidth(5);
        linhasDeBits.add(novoBit);
        painelDeBits.getChildren().add(novoBit);
        ultimoBit = 0;
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar.appendText("10");
        }); // fim do Platform.runLater
        contarBits = contarBits + 2;

        if (contarBits % 8 == 0) {
          Platform.runLater(() -> {
            Principal.areaDeTextoEnviar.appendText(" ");
          }); // fim do Platform.runLater
        } // fim do if
      } else if (stringDeBits.equals("11")){
        Line novoBit2 = new Line(50, 20, 100, 20);
        novoBit2.setStroke(Color.GREEN);
        novoBit2.setStrokeWidth(5);
        linhasDeBits.add(novoBit2);
        painelDeBits.getChildren().add(novoBit2);

        Line novoBit = new Line(0, 20, 50, 20);
        novoBit.setStroke(Color.GREEN);
        novoBit.setStrokeWidth(5);
        linhasDeBits.add(novoBit);
        painelDeBits.getChildren().add(novoBit);
        ultimoBit = 1;
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar.appendText("11");
        }); // fim do Platform.runLater
        contarBits = contarBits + 2;

        if (contarBits % 8 == 0) {
          Platform.runLater(() -> {
            Principal.areaDeTextoEnviar.appendText(" ");
          }); // fim do Platform.runLater
        } // fim do if
      } else {
        Line novoBit2 = new Line(50, 120, 100, 120);
        novoBit2.setStroke(Color.GREEN);
        novoBit2.setStrokeWidth(5);
        linhasDeBits.add(novoBit2);
        painelDeBits.getChildren().add(novoBit2);

        Line novoBit = new Line(0, 20, 50, 20);
        novoBit.setStroke(Color.GREEN);
        novoBit.setStrokeWidth(5);
        linhasDeBits.add(novoBit);
        painelDeBits.getChildren().add(novoBit);
        ultimoBit = 1;

        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar.appendText("01");
        }); // fim do Platform.runLater
        contarBits = contarBits + 2;

        if (contarBits % 8 == 0) {
          Platform.runLater(() -> {
            Principal.areaDeTextoEnviar.appendText(" ");
          }); // fim do Platform.runLater
        } // fim do if
      } // fim do else
    } else {
      if (ultimoBit == 1) {
        Line novoBit = new Line(100, 20, 100, 120);
        novoBit.setStroke(Color.GREEN);
        novoBit.setStrokeWidth(5);
        linhasDeBits.add(novoBit);
        painelDeBits.getChildren().add(novoBit);
        ultimoBit = -1;
      } // fim do if

      Line constante = new Line(0, 120, 100, 120);
      constante.setStroke(Color.RED);
      constante.setStrokeWidth(5);
      painelDeBits.getChildren().add(constante);
      linhasDeBits.add(constante);
    } // fim do else
  } // fim do metodo deslocarBitsManchester

  /* ***************************************************************
  * Metodo: iniciarAnimacao
  * Funcao: Inicia a animacao do fluxo de bits.
  * Parametros: int[] sequenciaDeBits
  * Retorno: void
  *************************************************************** */
  static void iniciarAnimacao(int[] sequenciaDeBits) {
    linhasDeBits.clear();

    criarConstantes();

    String arteAscii = "┏┓        ┓    ┏┓•   •     ┳┓              \n"
        + "┃ ┏┓┏┳┓┏┓┏┫┏┓  ┣ ┓ ┏ ┓┏┏┓  ┣┫┏┓┏┏┓┏┓╋┏┓┏┓┏┓\n"
        + "┗┛┗┻┛┗┗┗┻┗┻┗┻  ┻ ┗ ┛ ┗┗┗┻  ┛┗┗ ┗┗ ┣┛┗┗┛┛ ┗┻\n";

    Platform.runLater(() -> {
      Principal.areaDeTextoReceber.appendText("\n" + arteAscii + "\n");
      Principal.areaDeTextoEnviar.appendText("\n\n" + "Enviando: ");
      Principal.areaDeTextoReceber.appendText("Recebendo: ");
    }); // fim do Platform.runLater


    StringBuilder construtorString = new StringBuilder();

    for (int i = 0; i < sequenciaDeBits.length; i++) {
      for (int j = (8 * ManipularBits.posicaoByteEsquerdo(sequenciaDeBits[i])) - 1; j >= 0; j--) {
        construtorString.append(ManipularBits.lerBit(sequenciaDeBits[i], j));
      } // fim do for
    } // fim do for

    SEQUENCIA_DE_BITS_ESTATICO = construtorString.toString();
    SEQUENCIA_DE_BITS = SEQUENCIA_DE_BITS_ESTATICO;
    tamanhoBits = ((SEQUENCIA_DE_BITS.length()) + 5);

    if (CamadaFisicaTransmissora.tipoDeCodificacao == 0) {
      linhaDoTempo =
          new Timeline(new KeyFrame(Duration.seconds(0.3), event -> deslocarBitsBinario()));
    } else {
      linhaDoTempo =
          new Timeline(new KeyFrame(Duration.seconds(0.3), event -> deslocarBitsManchester()));
    } // fim do else

    linhaDoTempo.setCycleCount(Animation.INDEFINITE);
    linhaDoTempo.play();
  } // fim do metodo iniciarAnimacao
} // fim da classe AnimacaoFluxoDeBits
