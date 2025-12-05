/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 07/04/2024
* Nome.............: CamadaFisicaTransmissora.java
* Funcao...........: Classe que simula a camada fisica transmissora.
*************************************************************** */

import java.util.Arrays;

import javafx.application.Platform;

public class CamadaFisicaTransmissora extends Thread {
  private MeioDeComunicacao mdc;
  private int[] quadro;
  static int tipoDeCodificacao = 0;

  /* ***************************************************************
  * Metodo: run
  * Funcao: Metodo que inicia a thread
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public void run() {
    int quociente = quadro.length / 4;
    int resto = quadro.length % 4;

    if (resto != 0) {
      quociente++;
    } // fim do if

    int[] fluxoBrutoDeBits = new int[quociente];  // Cria um vetor de inteiros com o tamanho do quociente
    Arrays.fill(fluxoBrutoDeBits, 0); // Preenche o vetor com zeros

    switch (tipoDeCodificacao) {
      case 0: // codificao binaria
        fluxoBrutoDeBits = codificacaoBinaria(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar.appendText("\n" + "Codificacao: Binaria" + "\n");
        }); // fim do runLater
        break;
      case 1: // codificacao manchester
        fluxoBrutoDeBits = codificacaoManchester(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar.appendText("\n" + "Codificacao: Manchester" + "\n");
        }); // fim do runLater
        break;
      case 2: // codificacao manchester diferencial
        fluxoBrutoDeBits = codificacaoManchesterDiferencial(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar
              .appendText("\n" + "Codificacao: Manchester Diferencial" + "\n");
        }); // fim do runLater
        break;
    }// fim do switch/case

    for (int i = 0; i < fluxoBrutoDeBits.length; i++) {
      int num = fluxoBrutoDeBits[i];
      int posicao = i;
      try {
        Thread.sleep(1000);
      } catch (InterruptedException e) {
        e.printStackTrace();
      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoEnviar.appendText("\n" + "Fluxo bruto de bits" + "[" + posicao + "]"
            + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    // Instancia a classe MeioDeComunicacao e passa o fluxo bruto de bits
    mdc = new MeioDeComunicacao();
    mdc.meioDeComunicacao(fluxoBrutoDeBits);
  } // fim do metodo run

  /* ***************************************************************
  * Metodo: camadaFisicaTransmissora
  * Funcao: Faz a chamada da thread
  * Parametros: int[] quadro
  * Retorno: void
  *************************************************************** */
  public void camadaFisicaTransmissora(int[] quadro) {
    StringBuilder asciiArte = new StringBuilder();
    asciiArte.append("┏┓        ┓    ┏┓•   •     ┏┳┓          •        \n");
    asciiArte.append("┃ ┏┓┏┳┓┏┓┏┫┏┓  ┣ ┓ ┏ ┓┏┏┓   ┃ ┏┓┏┓┏┓┏┏┳┓┓┏┏┏┓┏┓┏┓\n");
    asciiArte.append("┗┛┗┻┛┗┗┗┻┗┻┗┻  ┻ ┗ ┛ ┗┗┗┻   ┻ ┛ ┗┻┛┗┛┛┗┗┗┛┛┗┛┛ ┗┻\n");

    Platform.runLater(() -> {
      Principal.areaDeTextoEnviar.appendText("\n\n" + asciiArte.toString());
    }); // fim do runLater
    this.quadro = quadro;
    start();
  } // fim do metodo camadaFisicaTransmissora

  /* ***************************************************************
  * Metodo: codificacaoBinaria
  * Funcao: Metodo que codifica o quadro em binario
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  private int[] codificacaoBinaria(int[] quadro) {
    return quadro;
  } // fim do metodo codificacaoBinaria

  /* ***************************************************************
  * Metodo: codificacaoManchester
  * Funcao: Metodo que codifica o quadro em manchester
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  private int[] codificacaoManchester(int[] quadro) {
    int[] fluxo;

    if (ManipularBits.checarBytesOcupados(quadro[quadro.length - 1]) <= 2) {
      fluxo = new int[(quadro.length * 2) - 1];
    } else {
      fluxo = new int[quadro.length * 2];
    } // fim do if
    int contador = 0;
    int indice = 0;
    int posicaoDoByte = 0;

    for (int j = 0; j < quadro.length; j++) {
      for (int i = 0; i < ManipularBits.checarBytesOcupados(quadro[j]) * 8; i++) {
        switch (i) {
          case 0:
            posicaoDoByte = (ManipularBits.checarBytesOcupados(quadro[j]) * 8) - 8;
            break;
          case 8:
            posicaoDoByte = (ManipularBits.checarBytesOcupados(quadro[j]) * 8) - 16;
            break;
          case 16:
            posicaoDoByte = (ManipularBits.checarBytesOcupados(quadro[j]) * 8) - 24;
            break;
          case 24:
            posicaoDoByte = (ManipularBits.checarBytesOcupados(quadro[j]) * 8) - 32;
            break;

          default:
            break;
        } // fim do switch

        if (i % 8 == 0 && ManipularBits.checarBytesOcupados(fluxo[contador]) == 2) {
          fluxo[contador] = ManipularBits.deslocarParaEsquerda(fluxo[contador], 16);
          indice = 0;
        } // fim do if

        if (i % 8 == 0 && ManipularBits.checarBytesOcupados(fluxo[contador]) == 4) {
          indice = 0;
          contador++;
        } // fim do if

        switch (ManipularBits.lerBit(quadro[j], posicaoDoByte)) {
          case 0:
            fluxo[contador] = ManipularBits.adicionarBit0(fluxo[contador], indice * 2 + 1);
            fluxo[contador] = ManipularBits.adicionarBit1(fluxo[contador], indice * 2);
            indice++;
            break;

          case 1:
            fluxo[contador] = ManipularBits.adicionarBit1(fluxo[contador], indice * 2 + 1);
            fluxo[contador] = ManipularBits.adicionarBit0(fluxo[contador], indice * 2);
            indice++;
            break;

          default:
            break;
        } // fim do switch
        posicaoDoByte++;
      } // fim do for
    } // fim do for
    return fluxo;
  } // fim do metodo codificacaoManchester

  /* ***************************************************************
  * Metodo: codificacaoManchesterDiferencial
  * Funcao: Metodo que codifica o quadro em manchester diferencial
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  private int[] codificacaoManchesterDiferencial(int[] quadro) {
    int[] fluxo;

    if (ManipularBits.checarBytesOcupados(quadro[quadro.length - 1]) <= 2) {
      fluxo = new int[(quadro.length * 2) - 1];
    } else {
      fluxo = new int[quadro.length * 2];
    } // fim do if
    int contador = 0;
    int indice = 0;
    int ultimoBit = 0; // Armazena o ultimo bit codificado

    for (int j = 0; j < quadro.length; j++) {
      int posicaoDoByte = (ManipularBits.checarBytesOcupados(quadro[j]) * 8) - 1;
      for (int i = (ManipularBits.checarBytesOcupados(quadro[j]) * 8) - 1; i >= 0; i--) {

        if ((i == 7 || i == 15 || i == 23 || i == 31)
            && ManipularBits.checarBytesOcupados(fluxo[contador]) == 4) {
          contador++;
        } // fim do if

        int bitAtual = ManipularBits.lerBit(quadro[j], posicaoDoByte);
        int bitCodificado;

        if (bitAtual == 1) {
          if (ultimoBit == 1) {
            bitCodificado = 0;
            ultimoBit = 0;
          } else {
            bitCodificado = 1;
            ultimoBit = 1;
          } // fim do if
        } else {
          bitCodificado = ultimoBit;
        } // fim do if

        switch (bitCodificado) {
          case 1:
            fluxo[contador] = ManipularBits.adicionarBit0(fluxo[contador], indice * 2 + 1);
            fluxo[contador] = ManipularBits.adicionarBit1(fluxo[contador], indice * 2);
            if (!((i == 0 || i == 8 || i == 16 || i == 24)
                && ManipularBits.checarBytesOcupados(fluxo[contador]) == 4)) {
              if (!(j == quadro.length - 1 && i == 0)) {
                fluxo[contador] = ManipularBits.deslocarParaEsquerda(fluxo[contador], 2);
              } // fim do if
            } // fim do if
            break;
          case 0:
            fluxo[contador] = ManipularBits.adicionarBit1(fluxo[contador], indice * 2 + 1);
            fluxo[contador] = ManipularBits.adicionarBit0(fluxo[contador], indice * 2);
            if (!((i == 0 || i == 8 || i == 16 || i == 24)
                && ManipularBits.checarBytesOcupados(fluxo[contador]) == 4)) {
              if (!(j == quadro.length - 1 && i == 0)) {
                fluxo[contador] = ManipularBits.deslocarParaEsquerda(fluxo[contador], 2);
              } // fim do if
            } // fim do if
            break;
          default:
            break;
        } // fim do switch
        posicaoDoByte--;
      } // fim do for
    } // fim do for
    return fluxo;
  } // fim do metodo codificacaoManchesterDiferencial
} // fim da classe CamadaFisicaTransmissora
