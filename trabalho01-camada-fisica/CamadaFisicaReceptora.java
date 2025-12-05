/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 07/04/2024
* Nome.............: CamadaFisicaReceptora.java
* Funcao...........: Classe que simula a camada fisica receptora.
*************************************************************** */

import javafx.application.Platform;

public class CamadaFisicaReceptora extends Thread {
  private CamadaDeAplicacaoReceptora cdar;
  private int[] fluxoBrutoDeBits;
  static int tipoDeDecodificacao = 0;

  /* ***************************************************************
  * Metodo: run
  * Funcao: Metodo que inicia a thread
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public void run() {
    int quadro[] = null;

    switch (tipoDeDecodificacao) {
      case 0: // decodificao binaria
        quadro = decodificacaoBinaria(fluxoBrutoDeBits);
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber.appendText("\n\n" + "Decodificacao: Binaria" + "\n");
        }); // fim do runLater
        break;
      case 1: // decodificacao manchester
        quadro = decodificacaoManchester(fluxoBrutoDeBits);
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber.appendText("\n\n" + "Decodificacao: Manchester" + "\n");
        }); // fim do runLater
        break;
      case 2: // decodificacao manchester diferencial
        quadro = decodificacaoManchesterDiferencial(fluxoBrutoDeBits);
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber
              .appendText("\n\n" + "Decodificacao: Manchester Diferencial" + "\n");
        }); // fim do runLater
        break;
    }// fim do switch/case

    for (int i = 0; i < quadro.length; i++) {
      int num = quadro[i];
      int posicao = i;
      try {
        Thread.sleep(1000);
      } catch (InterruptedException e) {
        e.printStackTrace();
      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoReceber.appendText(
            "\n" + "quadro" + "[" + posicao + "]" + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    // Instancia a classe CamadaDeAplicacaoReceptora e passa o quadro como parametro
    cdar = new CamadaDeAplicacaoReceptora();
    cdar.camadaDeAplicacaoReceptora(quadro);
  }

  /* ***************************************************************
  * Metodo: camadaFisicaReceptora
  * Funcao: Metodo que recebe o fluxo bruto de bits
  * Parametros: int[] fluxoBrutoDeBits
  * Retorno: void
  *************************************************************** */
  public void camadaFisicaReceptora(int[] fluxoBrutoDeBits) {
    this.fluxoBrutoDeBits = fluxoBrutoDeBits;

    Platform.runLater(() -> {
      Principal.areaDeTextoReceber.appendText("\n");
    }); // fim do runLater

    for (int i = 0; i < fluxoBrutoDeBits.length; i++) {
      int num = fluxoBrutoDeBits[i];
      int posicao = i;
      try {
        Thread.sleep(1000);
      } catch (InterruptedException e) {
        e.printStackTrace();
      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoReceber.appendText("\n" + "Fluxo bruto de bits" + "[" + posicao + "]"
            + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    start();
  } // fim do metodo camadaFisicaReceptora

  /* ***************************************************************
  * Metodo: decodificacaoBinaria
  * Funcao: Metodo que decodifica o fluxo bruto de bits em binario
  * Parametros: int[] fluxoBrutoDeBits
  * Retorno: int[]
  *************************************************************** */
  private int[] decodificacaoBinaria(int[] fluxoBrutoDeBits) {
    return fluxoBrutoDeBits;
  } // fim do metodo decodificacaoBinaria

  /* ***************************************************************
  * Metodo: decodificacaoManchester
  * Funcao: Metodo que decodifica o fluxo bruto de bits em manchester
  * Parametros: int[] fluxoBrutoDeBits
  * Retorno: int[]
  *************************************************************** */
  private int[] decodificacaoManchester(int[] fluxo) {
    int[] quadro = new int[(fluxo.length + 1) / 2];
    int indice = quadro.length - 1;
    int posicaoDoByte = 0;

    int bytes =
        ((fluxo.length - 1) * 2) + (ManipularBits.checarBytesOcupados(fluxo[fluxo.length - 1]) / 2);
    int maiorMultiploDe4 = (bytes / 4) * 4;
    int resto = bytes - maiorMultiploDe4;

    for (int i = fluxo.length - 1; i >= 0; i -= 1) {
      for (int j = 0; j < 16; j++) {
        int bit1 = ManipularBits.lerBit(fluxo[i], j * 2);
        int bit2 = ManipularBits.lerBit(fluxo[i], j * 2 + 1);

        if (!(bit1 == 0 && bit2 == 0)) {
          // Logica de decodificacao de Manchester
          if (bit1 == 0 && bit2 == 1) {
            // Transicao de baixo para alto representa o bit 1
            quadro[indice] = ManipularBits.adicionarBit1(quadro[indice], posicaoDoByte);
          } else if (bit1 == 1 && bit2 == 0) {
            // Transicao de alto para baixo representa o bit 0
            quadro[indice] = ManipularBits.adicionarBit0(quadro[indice], posicaoDoByte);
          } // fim do if

          posicaoDoByte++;

          switch (resto) {
            case 1:
              if (posicaoDoByte == 8) {
                posicaoDoByte = 0;
                resto = -1;
                indice--;
              } // fim do if
              break;

            case 2:
              if (posicaoDoByte == 16) {
                posicaoDoByte = 0;
                resto = -1;
                indice--;
              } // fim do if
              break;

            case 3:
              if (posicaoDoByte == 24) {
                posicaoDoByte = 0;
                resto = -1;
                indice--;
              } // fim do if
              break;

            default:
              break;
          } // fim do switch

          if (posicaoDoByte == 32) {
            posicaoDoByte = 0;
            indice--;
          } // fim do if
        } // fim do if
      } // fim do for
    } // fim do for
    return quadro;
  } // fim do metodo decodificacaoManchester

  /* ***************************************************************
  * Metodo: decodificacaoManchesterDiferencial
  * Funcao: Metodo que decodifica o fluxo bruto de bits em manchester diferencial
  * Parametros: int[] fluxo
  * Retorno: int[]
  *************************************************************** */
  private int[] decodificacaoManchesterDiferencial(int[] fluxo) {
    int[] quadro = new int[(fluxo.length + 1) / 2];

    int bytes =
        ((fluxo.length - 1) * 2) + (ManipularBits.checarBytesOcupados(fluxo[fluxo.length - 1]) / 2);
    int maiorMultiploDe4 = (bytes / 4) * 4;
    int resto = bytes - maiorMultiploDe4;

    int indice = quadro.length - 1;
    int posicaoDoByte = 0;
    int caso = 0;

    switch (resto) {
      case 1:
        caso = 1;
        break;
      case 2:
        caso = 2;
        break;
      case 3:
        caso = 3;
        break;
      default:
        break;
    } // fim do switch

    for (int i = fluxo.length - 1; i >= 0; i -= 1) {
      for (int j = 0; j < (ManipularBits.checarBytesOcupados(fluxo[i]) * 8) / 2; j++) {
        int bit1; // posicao impar
        int bit2; // posicao par

        if (j == ((ManipularBits.checarBytesOcupados(fluxo[i]) * 8) / 2) - 1) {
          if (i == 0) {
            if (ManipularBits.lerBit(fluxo[i],
                (ManipularBits.checarBytesOcupados(fluxo[i]) * 8) - 1) == 1) {
              bit1 = 1;
              bit2 = 0;
            } else {
              bit1 = 1;
              bit2 = 1;
            } // fim do if
          } else {
            bit1 = ManipularBits.lerBit(fluxo[i], j * 2 + 1); // posicao impar
            bit2 = ManipularBits.lerBit(fluxo[i - 1], 0); // posicao par
          } // fim do if
        } else {
          bit1 = ManipularBits.lerBit(fluxo[i], j * 2 + 1); // posicao impar
          bit2 = ManipularBits.lerBit(fluxo[i], j * 2 + 2); // posicao par
        } // fim do if
        // Logica de decodificacao de Manchester Diferencial
        if ((bit1 == 1 && bit2 == 1) || (bit1 == 0 && bit2 == 0)) {
          // Nao haver transicao representa o bit 1
          quadro[indice] = ManipularBits.adicionarBit1(quadro[indice], posicaoDoByte);
        } else if ((bit1 == 1 && bit2 == 0) || (bit1 == 0 && bit2 == 1)) {
          // Haver transicao representa o bit 0
          quadro[indice] = ManipularBits.adicionarBit0(quadro[indice], posicaoDoByte);
        } // fim do if
        posicaoDoByte++;

        switch (caso) {
          case 1:
            if (posicaoDoByte == 8) {
              posicaoDoByte = 0;
              caso = -1;
              indice--;
            } // fim do if
            break;

          case 2:
            if (posicaoDoByte == 16) {
              posicaoDoByte = 0;
              caso = -1;
              indice--;
            } // fim do if
            break;

          case 3:
            if (posicaoDoByte == 24) {
              posicaoDoByte = 0;
              caso = -1;
              indice--;
            } // fim do if
            break;

          default:
            break;
        } // fim do switch

        if (posicaoDoByte == 32) {
          posicaoDoByte = 0;
          indice--;
        } // fim do if
      } // fim do for
    } // fim do for

    return quadro;
  } // fim do metodo decodificacaoManchesterDiferencial
} // fim da classe CamadaFisicaReceptora
