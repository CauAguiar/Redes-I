/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 07/04/2024
* Nome.............: CamadaDeAplicacaoReceptora.java
* Funcao...........: Classe que simula a camada de aplicacao receptora.
*************************************************************** */

import javafx.application.Platform;

public class CamadaDeAplicacaoReceptora {
  private AplicacaoReceptora ar;

  /* ***************************************************************
  * Metodo: camadaDeAplicacaoReceptora
  * Funcao: Metodo que recebe o quadro e decodifica para int ascii
  * Parametros: int[] quadro
  * Retorno: void
  *************************************************************** */
  public void camadaDeAplicacaoReceptora(int[] quadro) {
    StringBuilder sb = new StringBuilder();
    sb.append("┏┓        ┓     ┓    ┏┓  ┓•          ┳┓\n");
    sb.append("┃ ┏┓┏┳┓┏┓┏┫┏┓  ┏┫┏┓  ┣┫┏┓┃┓┏┏┓┏┏┓┏┓  ┣┫┏┓┏┏┓┏┓╋┏┓┏┓┏┓\n");
    sb.append("┗┛┗┻┛┗┗┗┻┗┻┗┻  ┗┻┗   ┛┗┣┛┗┗┗┗┻┗┗┻┗┛  ┛┗┗ ┗┗ ┣┛┗┗┛┛ ┗┻\n");

    Platform.runLater(() -> {
      Principal.areaDeTextoReceber.appendText("\n\n" + sb.toString() + "\n");
    }); // fim do runLater

    int[] ascii = decodificarQuadroParaIntAscii(quadro);

    String mensagem = "";

    for (int i = 0; i < ascii.length; i++) {
      int finalChar = ascii[i];
      Platform.runLater(() -> {
        Principal.areaDeTextoReceber
            .appendText(ManipularBits.mostrarBits(finalChar) + "= " + finalChar + "\n");
      }); // fim do runLater
      try {
        Thread.sleep(1000);
      } catch (InterruptedException e) {
        e.printStackTrace();
      } // fim do try/catch
    } // fim do for

    StringBuilder sb2 = new StringBuilder();
    for (int i = 0; i < ascii.length; i++) {
      int finalChar = ascii[i];
      Platform.runLater(() -> {
        Principal.areaDeTextoReceber
            .appendText("\n" + "ascii[" + finalChar + "]: " + (char) finalChar);
      }); // fim do runLater
      try {
        Thread.sleep(1000);
      } catch (InterruptedException e) {
        e.printStackTrace();
      } // fim do try/catch
      sb2.append((char) ascii[i]);
    } // fim do for
    mensagem = sb2.toString();

    ar = new AplicacaoReceptora();
    ar.aplicacaoReceptora(mensagem);
  } // fim do metodo camadaDeAplicacaoReceptora

  /* ***************************************************************
  * Metodo: decodificarQuadroParaIntAscii
  * Funcao: Metodo que decodifica o quadro para int ascii
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  private int[] decodificarQuadroParaIntAscii(int[] quadro) {
    int[] ascii = new int[((quadro.length - 1) * 4
        + ManipularBits.checarBytesOcupados(quadro[quadro.length - 1]))];

    int pos = 0;

    for (int i = 0; i < quadro.length; i++) {
      if (i == quadro.length - 1) {
        int occupied = ManipularBits.checarBytesOcupados(quadro[i]);

        if (occupied == 4) {
          ascii[pos] = ManipularBits.lerBits(quadro[i], 31, 8);
          pos++;
          ascii[pos] = ManipularBits.lerBits(quadro[i], 23, 8);
          pos++;
          ascii[pos] = ManipularBits.lerBits(quadro[i], 15, 8);
          pos++;
          ascii[pos] = ManipularBits.lerBits(quadro[i], 7, 8);
          pos++;
        } // fim do if

        if (occupied == 3) {
          ascii[pos] = ManipularBits.lerBits(quadro[i], 23, 8);
          pos++;
          ascii[pos] = ManipularBits.lerBits(quadro[i], 15, 8);
          pos++;
          ascii[pos] = ManipularBits.lerBits(quadro[i], 7, 8);
          pos++;
        } // fim do if

        if (occupied == 2) {
          ascii[pos] = ManipularBits.lerBits(quadro[i], 15, 8);
          pos++;
          ascii[pos] = ManipularBits.lerBits(quadro[i], 7, 8);
          pos++;
        } // fim do if

        if (occupied == 1) {
          ascii[pos] = ManipularBits.lerBits(quadro[i], 7, 8);
          pos++;
        } // fim do if

      } else {
        ascii[pos] = ManipularBits.lerBits(quadro[i], 31, 8);
        pos++;
        ascii[pos] = ManipularBits.lerBits(quadro[i], 23, 8);
        pos++;
        ascii[pos] = ManipularBits.lerBits(quadro[i], 15, 8);
        pos++;
        ascii[pos] = ManipularBits.lerBits(quadro[i], 7, 8);
        pos++;
      } // fim do if
    } // fim do for

    return ascii;

  } // fim do metodo decodificarQuadroParaIntAscii
} // fim da classe CamadaDeAplicacaoReceptora
