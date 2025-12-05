/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 05/05/2024
* Nome.............: CamadaDeAplicacaoTransmissora.java
* Funcao...........: Classe que simula a camada de aplicacao transmissora.
*************************************************************** */

import java.util.Arrays;

import javafx.application.Platform;

public class CamadaDeAplicacaoTransmissora extends Thread {
  private CamadaEnlaceDadosTransmissora cedt;
  private String mensagem;

  /* ***************************************************************
  * Metodo: camadaDeAplicacaoTransmissora
  * Funcao: Faz iniciar a thread e recebe a mensagem
  * Parametros: String mensagem
  * Retorno: void
  *************************************************************** */
  public void camadaDeAplicacaoTransmissora(String mensagem) {
    this.mensagem = mensagem;
    start();
  } // fim do metodo camadaDeAplicacaoTransmissora

  /* ***************************************************************
  * Metodo: run
  * Funcao: Metodo que inicia a thread
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public void run() {
    int ascii[] = new int[mensagem.length()];

    StringBuilder asciiArte2 = new StringBuilder();
    asciiArte2.append("┏┓        ┓    ┓   ┏┓  ┓•        ┏┳┓          •   \n");
    asciiArte2.append("┃ ┏┓┏┳┓┏┓┏┫┏┓ ┏┫┏┓ ┣┫┏┓┃┓┏┏┓┏┏┓┏┓ ┃ ┏┓┏┓┏┓┏┏┳┓┓┏┏┏┓┏┓┏┓\n");
    asciiArte2.append("┗┛┗┻┛┗┗┗┻┗┻┗┻ ┗┻┗  ┛┗┣┛┗┗┗┗┻┗┗┻┗┛ ┻ ┛ ┗┻┛┗┛┛┗┗┗┛┛┗┛┛ ┗┻\n");

    Platform.runLater(() -> {
      Principal.areaDeTextoEnviar.appendText("\n" + asciiArte2.toString());
      Principal.areaDeTextoEnviar.appendText("\n" + "A mensagem para enviar: " + mensagem + "\n");
    }); // fim do runLater

    for (int i = 0; i < mensagem.length(); i++) {
      ascii[i] = mensagem.charAt(i);

      while (Principal.areaDeTextoEnviar == null) {
        try {
          Thread.sleep(500);
        } catch (InterruptedException e) {
          e.printStackTrace();
        } // fim do try/catch
      } // fim do while

      char finalChar = mensagem.charAt(i);
      int finalI = ascii[i];

      Platform.runLater(() -> {
        Principal.areaDeTextoEnviar.appendText("\n" + "[" + finalChar + "]: ascii[" + finalI
            + "] = " + ManipularBits.mostrarBits(finalI));
      }); // fim do runLater

      try {
        Thread.sleep(500);
      } catch (InterruptedException e) {
        e.printStackTrace();
      } // fim do try/catch
    } // fim do for

    Platform.runLater(() -> {
      Principal.areaDeTextoEnviar.appendText("\n");
    }); // fim do runLater

    // Instancia a classe CamadaFisicaTransmissora e passa o quadro como parametro
    cedt = new CamadaEnlaceDadosTransmissora();
    cedt.camadaEnlaceDadosTransmissora(intAsciiParaQuadro(ascii));
  } // fim do metodo run

  /* ***************************************************************
  * Metodo: intAsciiParaQuadro
  * Funcao: Metodo que converte o array de inteiros ascii em um quadro
  * Parametros: int[] ascii
  * Retorno: int[]
  *************************************************************** */
  private int[] intAsciiParaQuadro(int[] ascii) {
    int quociente = ascii.length / 4;
    int resto = ascii.length % 4;

    if (resto != 0) {
      quociente++;
    } // fim do if

    int[] quadro = new int[quociente];
    Arrays.fill(quadro, 0);

    int asciiCount = 0;
    int intContar = 0;

    for (int i = 0; i < ascii.length; i++) {
      quadro[intContar] = ManipularBits.inserirBits(quadro[intContar], ascii[i]/* , 24 */);

      if (asciiCount != 3 && i != ascii.length - 1) {
        quadro[intContar] = ManipularBits.deslocarParaEsquerda(quadro[intContar], 8);
      } // fim do if

      asciiCount++;

      if (asciiCount == 4) {
        asciiCount = 0;
        intContar++;
      } // fim do if
    } // fim do for

    for (int i = 0; i < quadro.length; i++) {
      int num = quadro[i];
      int posicao = i;

      Platform.runLater(() -> {
        Principal.areaDeTextoEnviar.appendText(
            "\n" + "quadro" + "[" + posicao + "]" + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
 
      try {
        Thread.sleep(500);
      } catch (InterruptedException e) {
        e.printStackTrace();
      } // fim do try/catch
    } // fim do for

    return quadro;
  } // fim do metodo intAsciiParaQuadro
} // fim da classe CamadaDeAplicacaoTransmissora
