/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 05/05/2024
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

    int[] fluxoBrutoDeBits = new int[quociente]; // Cria um vetor de inteiros com o tamanho do quociente
    Arrays.fill(fluxoBrutoDeBits, 0); // Preenche o vetor com zeros

    switch (tipoDeCodificacao) {
      case 0: // codificao binaria
        fluxoBrutoDeBits = codificacaoBinaria(quadro);
        break;
      case 1: // codificacao manchester
        fluxoBrutoDeBits = codificacaoManchester(quadro);
        break;
      case 2: // codificacao manchester diferencial
        fluxoBrutoDeBits = codificacaoManchesterDiferencial(quadro);
        break;
    }// fim do switch/case

    if (CamadaEnlaceDadosTransmissora.tipoDeEnquadramento == 3) {
      Platform.runLater(() -> {
        Principal.areaDeTextoEnviar
            .appendText("\n\n" + "Enquadramento: Violacao da Camada Fisica" + "\n");
      }); // fim do runLater

      for (int i = 0; i < fluxoBrutoDeBits.length; i++) {
        int num = fluxoBrutoDeBits[i];
        int posicao = i;
        try {
          Thread.sleep(500);
        } catch (InterruptedException e) {
          e.printStackTrace();
        } // fim do try/catch
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar.appendText("\n" + "Quadro Enquadrado" + "[" + posicao + "]"
              + ": " + ManipularBits.mostrarBits(num));
        }); // fim do runLater
      } // fim do for
    }// fim do if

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

    Platform.runLater(() -> {
      Principal.areaDeTextoEnviar.appendText("\n" + "Codificacao: Binaria" + "\n");
    }); // fim do runLater

    for (int i = 0; i < quadro.length; i++) {
      int num = quadro[i];
      int posicao = i;
      try {
        Thread.sleep(500);
      } catch (InterruptedException e) {
        e.printStackTrace();
      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoEnviar.appendText("\n" + "Fluxo bruto de bits" + "[" + posicao + "]"
            + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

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

    if (ManipularBits.posicaoByteEsquerdo(quadro[quadro.length - 1]) <= 2) {
      fluxo = new int[(quadro.length * 2) - 1];
    } else {
      fluxo = new int[quadro.length * 2];
    } // fim do if
    int contador = 0;
    int indice = 0;
    int posicaoDoByte = 0;

    for (int j = 0; j < quadro.length; j++) {
      for (int i = 0; i < ManipularBits.posicaoByteEsquerdo(quadro[j]) * 8; i++) {
        switch (i) {
          case 0:
            posicaoDoByte = (ManipularBits.posicaoByteEsquerdo(quadro[j]) * 8) - 8;
            break;
          case 8:
            posicaoDoByte = (ManipularBits.posicaoByteEsquerdo(quadro[j]) * 8) - 16;
            break;
          case 16:
            posicaoDoByte = (ManipularBits.posicaoByteEsquerdo(quadro[j]) * 8) - 24;
            break;
          case 24:
            posicaoDoByte = (ManipularBits.posicaoByteEsquerdo(quadro[j]) * 8) - 32;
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

    Platform.runLater(() -> {
      Principal.areaDeTextoEnviar.appendText("\n" + "Codificacao: Manchester" + "\n");
    }); // fim do runLater

    for (int i = 0; i < quadro.length; i++) {
      int num = quadro[i];
      int posicao = i;
      try {
        Thread.sleep(500);
      } catch (InterruptedException e) {
        e.printStackTrace();
      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoEnviar.appendText("\n" + "Fluxo bruto de bits" + "[" + posicao + "]"
            + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    if (CamadaEnlaceDadosTransmissora.tipoDeEnquadramento == 3) {
      int[] fluxoEnquadrado = adicionarFlagViolacaoDaCamadaFisica(fluxo);
      return fluxoEnquadrado;
    } else {
      return fluxo;
    } // fim do if
  } // fim do metodo codificacaoManchester

  /* ***************************************************************
  * Metodo: codificacaoManchesterDiferencial
  * Funcao: Metodo que codifica o quadro em manchester diferencial
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  private int[] codificacaoManchesterDiferencial(int[] quadro) {
    int[] fluxo;

    if (ManipularBits.posicaoByteEsquerdo(quadro[quadro.length - 1]) <= 2) {
      fluxo = new int[(quadro.length * 2) - 1];
    } else {
      fluxo = new int[quadro.length * 2];
    } // fim do if
    int contador = 0;
    int indice = 0;
    int ultimoBit = 0; // Armazena o ultimo bit codificado

    for (int j = 0; j < quadro.length; j++) {
      int posicaoDoByte = (ManipularBits.posicaoByteEsquerdo(quadro[j]) * 8) - 1;
      for (int i = (ManipularBits.posicaoByteEsquerdo(quadro[j]) * 8) - 1; i >= 0; i--) {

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


    Platform.runLater(() -> {
      Principal.areaDeTextoEnviar.appendText("\n" + "Codificacao: Manchester Diferencial" + "\n");
    }); // fim do runLater

    for (int i = 0; i < quadro.length; i++) {
      int num = quadro[i];
      int posicao = i;
      try {
        Thread.sleep(500);
      } catch (InterruptedException e) {
        e.printStackTrace();
      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoEnviar.appendText("\n" + "Fluxo bruto de bits" + "[" + posicao + "]"
            + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    if (CamadaEnlaceDadosTransmissora.tipoDeEnquadramento == 3) {
      int[] fluxoEnquadrado = adicionarFlagViolacaoDaCamadaFisica(fluxo);
      return fluxoEnquadrado;
    } else {
      return fluxo;
    } // fim do if
  } // fim do metodo codificacaoManchesterDiferencial

  /* ***************************************************************
  * Metodo: adicionarFlagViolacaoDaCamadaFisica
  * Funcao: Metodo que adiciona a flag de violacao da camada fisica
  * Parametros: int[] fluxo
  * Retorno: int[]
  *************************************************************** */
  private int[] adicionarFlagViolacaoDaCamadaFisica(int[] fluxo) {
    int somaBytes = 0;

    for (int i = 0; i < fluxo.length; i++) {
      somaBytes += ManipularBits.checarBytesOcupados(fluxo[i]);
    }// fim do for

    int tamanho = (int) Math.ceil((double) somaBytes / 3);
    int resto = somaBytes % 3;
    if (resto == 0) {
      resto = 3;
    }// fim do if

    int divisaoPadrao = 6;

    int[] quadroDesenquadrado = new int[tamanho];

    int k = 0;
    int pos = 0;
    int contador = 0;

    for (int i = 0; i < fluxo.length; i++) {
      for (int j = (ManipularBits.checarBytesOcupados(fluxo[i]) * 8) - 1; j >= 0; j--) {

        if (ManipularBits.lerBit(fluxo[i], j) == 1) {

          quadroDesenquadrado[k] = ManipularBits.adicionarBit1(quadroDesenquadrado[k], 0);
          if (pos != (((divisaoPadrao * 4) + 8) - 1)) {
            quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
          }// fim do if
          pos++;
          if (pos == 32) {
            k++;
            pos = 0;
          }// fim do if

          contador++;

          if (k == quadroDesenquadrado.length - 1) {
            divisaoPadrao = (resto * 8) / 4;
          }// fim do if

          if (contador == divisaoPadrao) {
            quadroDesenquadrado[k] = ManipularBits.adicionarBit1(quadroDesenquadrado[k], 0);
            if (pos != (((divisaoPadrao * 4) + 8) - 1)) {
              quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
            }// fim do if
            pos++;

            if (pos == 32) {
              k++;
              pos = 0;
            }// fim do if

            quadroDesenquadrado[k] = ManipularBits.adicionarBit1(quadroDesenquadrado[k], 0);
            if (pos != (((divisaoPadrao * 4) + 8) - 1)) {
              quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
            }// fim do if
            pos++;

            if (pos == 32) {
              k++;
              pos = 0;
            }// fim do if

            contador = 0;
          }// fim do if

        } else {
          quadroDesenquadrado[k] = ManipularBits.adicionarBit0(quadroDesenquadrado[k], 0);
          if (pos != (((divisaoPadrao * 4) + 8) - 1)) {
            quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
          }// fim do if
          pos++;
          if (pos == 32) {
            k++;
            pos = 0;
          }// fim do if

          contador++;


          if (k == quadroDesenquadrado.length - 1) {
            divisaoPadrao = (resto * 8) / 4;
          }// fim do if

          if (contador == divisaoPadrao) {
            quadroDesenquadrado[k] = ManipularBits.adicionarBit1(quadroDesenquadrado[k], 0);
            if (pos != (((divisaoPadrao * 4) + 8) - 1)) {
              quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
            }// fim do if
            pos++;

            if (pos == 32) {
              k++;
              pos = 0;
            }// fim do if

            quadroDesenquadrado[k] = ManipularBits.adicionarBit1(quadroDesenquadrado[k], 0);
            if (pos != (((divisaoPadrao * 4) + 8) - 1)) {
              quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
            }// fim do if
            pos++;

            if (pos == 32) {
              k++;
              pos = 0;
            }// fim do if

            contador = 0;
          }// fim do if
        }// fim do if
      }// fim do for
    }// fim do for
    return quadroDesenquadrado;
  }// fim do metodo adicionarFlagViolacaoDaCamadaFisica
} // fim da classe CamadaFisicaTransmissora
