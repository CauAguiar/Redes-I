/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 25/05/2024
* Nome.............: CamadaFisicaTransmissora.java
* Funcao...........: Classe que simula a camada fisica transmissora.
*************************************************************** */

import java.util.ArrayList;
import java.util.Arrays;

import javafx.application.Platform;

public class CamadaFisicaTransmissora extends Thread {
  private MeioDeComunicacao mdc;
  private int[] quadro;
  private ArrayList<Integer> posicoes;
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
        Thread.sleep(20);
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

    int contador = 0;
    int indice = 0;
    int posicaoDoByte = 0;

    int tamanho = 0;

    if(CamadaEnlaceDadosTransmissora.tipoDeEnquadramento == 3) {
      tamanho = ManipularBits.checarBytesOcupados(quadro[quadro.length - 1]) * 8 + 32*(quadro.length - 1);
    } else {
      tamanho = CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.size() - 1);
    }// fim do if
    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    }// fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

    if (((posicoes.get(quadro.length - 1)+1)/8) <= 2) {
      fluxo = new int[(quadro.length * 2) - 1];
    } else {
      fluxo = new int[quadro.length * 2];
    } // fim do if

    for (int j = 0; j < quadro.length; j++) {
      for (int i = 0; i < (posicoes.get(j)+1); i++) {
        switch (i) {
          case 0:
            posicaoDoByte = (posicoes.get(j)+1) - 8;
            break;
          case 8:
            posicaoDoByte = (posicoes.get(j)+1) - 16;
            break;
          case 16:
            posicaoDoByte = (posicoes.get(j)+1) - 24;
            break;
          case 24:
            posicaoDoByte = (posicoes.get(j)+1) - 32;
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

    for (int i = 0; i < fluxo.length; i++) {
      int num = fluxo[i];
      int posicao = i;
      try {
        Thread.sleep(20);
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
      if (CamadaEnlaceDadosTransmissora.tipoDeEnquadramento == 3) {
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar
              .appendText("\n\n" + "Enquadramento: Violacao da Camada Fisica" + "\n");
        }); // fim do runLater
  
        for (int i = 0; i < fluxoEnquadrado.length; i++) {
          int num = fluxoEnquadrado[i];
          int posicao = i;
          try {
            Thread.sleep(20);
          } catch (InterruptedException e) {
            e.printStackTrace();
          } // fim do try/catch
          Platform.runLater(() -> {
            Principal.areaDeTextoEnviar.appendText("\n" + "Quadro Enquadrado" + "[" + posicao + "]"
                + ": " + ManipularBits.mostrarBits(num));
          }); // fim do runLater
        } // fim do for
      }// fim do if
      int[] fluxoControle = adicionarControleDeErro(fluxoEnquadrado);
      return fluxoControle;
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

    int tamanho = 0;

    if(CamadaEnlaceDadosTransmissora.tipoDeEnquadramento == 3) {
      tamanho = ManipularBits.checarBytesOcupados(quadro[quadro.length - 1]) * 8 + 32*(quadro.length - 1);
    } else {
      tamanho = CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.size() - 1);
    }// fim do if

    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    }// fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

    if (((posicoes.get(quadro.length - 1)+1)/8) <= 2) {
      fluxo = new int[(quadro.length * 2) - 1];
    } else {
      fluxo = new int[quadro.length * 2];
    } // fim do if
    int contador = 0;
    int indice = 0;
    int ultimoBit = 0; // Armazena o ultimo bit codificado

    for (int j = 0; j < quadro.length; j++) {
      int posicaoDoByte = posicoes.get(j);
      for (int i = posicoes.get(j); i >= 0; i--) {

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

    for (int i = 0; i < fluxo.length; i++) {
      int num = fluxo[i];
      int posicao = i;
      try {
        Thread.sleep(20);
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
      if (CamadaEnlaceDadosTransmissora.tipoDeEnquadramento == 3) {
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar
              .appendText("\n\n" + "Enquadramento: Violacao da Camada Fisica" + "\n");
        }); // fim do runLater
  
        for (int i = 0; i < fluxoEnquadrado.length; i++) {
          int num = fluxoEnquadrado[i];
          int posicao = i;
          try {
            Thread.sleep(20);
          } catch (InterruptedException e) {
            e.printStackTrace();
          } // fim do try/catch
          Platform.runLater(() -> {
            Principal.areaDeTextoEnviar.appendText("\n" + "Quadro Enquadrado" + "[" + posicao + "]"
                + ": " + ManipularBits.mostrarBits(num));
          }); // fim do runLater
        } // fim do for
      }// fim do if
      int[] fluxoControle = adicionarControleDeErro(fluxoEnquadrado);
      return fluxoControle;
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
  private static int[] adicionarFlagViolacaoDaCamadaFisica(int[] fluxo) {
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
    int quantidadeBits = 0;

    for (int i = 0; i < fluxo.length; i++) {
      for (int j = (ManipularBits.checarBytesOcupados(fluxo[i]) * 8) - 1; j >= 0; j--) {
        if (ManipularBits.lerBit(fluxo[i], j) == 1) {

          quadroDesenquadrado[k] = ManipularBits.adicionarBit1(quadroDesenquadrado[k], 0);
          quantidadeBits++;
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
            quantidadeBits++;
            if (pos != (((divisaoPadrao * 4) + 8) - 1)) {
              quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
            }// fim do if
            pos++;

            if (pos == 32) {
              k++;
              pos = 0;
            }// fim do if

            quadroDesenquadrado[k] = ManipularBits.adicionarBit1(quadroDesenquadrado[k], 0);
            quantidadeBits++;
            if (pos != (((divisaoPadrao * 4) + 8) - 1)) {
              quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
            }// fim do if
            pos++;

            CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.add(quantidadeBits);

            if (pos == 32) {
              k++;
              pos = 0;
            }// fim do if

            contador = 0;
          }// fim do if

        } else {
          quadroDesenquadrado[k] = ManipularBits.adicionarBit0(quadroDesenquadrado[k], 0);
          quantidadeBits++;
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
            quantidadeBits++;
            if (pos != (((divisaoPadrao * 4) + 8) - 1)) {
              quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
            }// fim do if
            pos++;

            if (pos == 32) {
              k++;
              pos = 0;
            }// fim do if

            quadroDesenquadrado[k] = ManipularBits.adicionarBit1(quadroDesenquadrado[k], 0);
            quantidadeBits++;
            if (pos != (((divisaoPadrao * 4) + 8) - 1)) {
              quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
            }// fim do if
            pos++;

            CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.add(quantidadeBits);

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

  /* ***************************************************************
  * Metodo: adicionarControleDeErro
  * Funcao: Metodo que adiciona o controle de erro
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public static int[] adicionarControleDeErro(int quadro[]) {
    int[] quadroErro = null;
    switch (CamadaEnlaceDadosTransmissora.tipoDeControleDeErro) {
      case 0: //bit de paridade par
        quadroErro = adicionarControleDeErroBitParidadePar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar.appendText("\n\n" + "Controle de Erro: Bit de Paridade (Par)" + "\n");
        }); // fim do runLater
        break;
      case 1: //bit de paridade impar
        quadroErro = adicionarControleDeErroBitParidadeImpar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar.appendText("\n\n" + "Controle de Erro: Bit de Paridade (Impar)" + "\n");
        }); // fim do runLater
        break;
      case 2: //CRC
        quadroErro = adicionarControleDeErroCRC(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar.appendText("\n\n" + "Controle de Erro: CRC" + "\n");
        }); // fim do runLater
        break;
      case 3: //codigo de Hamming
        quadroErro = adicionarControleDeErroCodigoDeHamming(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar.appendText("\n\n" + "Controle de Erro: Codigo de Hamming" + "\n");
        }); // fim do runLater
        break;
    }//fim do switch/case

    for (int i = 0; i < quadroErro.length; i++) {
      int num = quadroErro[i];
      int posicao = i;
      try {
        Thread.sleep(20);
      } catch (InterruptedException e) {
        e.printStackTrace();
      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoEnviar.appendText("\n" + "Quadro com Controle de Erro" + "[" + posicao + "]"
            + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    return quadroErro;
  }// fim do metodo camadaEnlaceDadosTransmissoraControleDeErro

  /* ***************************************************************
  * Metodo: adicionarControleDeErroBitParidadePar
  * Funcao: Metodo que adiciona o controle de erro bit paridade par
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public static int[] adicionarControleDeErroBitParidadePar(int quadro[]) {
    ArrayList<Integer> posicaoQuadros = new ArrayList<Integer>();
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    int numerosParidade = 0;

    int quantidade = 0;
    int y = 0;

    for (int i = 0; i < quadro.length; i++) {
      for (int x = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; x >= 0; x--) {
        int bitLido = ManipularBits.lerBit(quadro[i], x);
        quadros.add(bitLido);
        quantidade++;

        if (bitLido == 1) {
          numerosParidade++;
        } // fim do if

        if (y < CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.size()) {
          if (quantidade == CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(y)) {
            posicaoQuadros.add(quadros.size());

            if (numerosParidade % 2 == 0) {
              quadros.add(0);
            } else {
              quadros.add(1);
            } // fim do if
            numerosParidade = 0;
            y++;
          } // fim do if
        }// fim do if
      } // fim do for
    } // fim do for

    //! funcao para transformar arraylist em int[]
    int[] quadroControleDeErro = new int[(int) Math.ceil((double) quadros.size() / 32)];

    int k = 31;
    int j = 0;
    for (int i = 0; i < quadros.size(); i++) {
      if (k == -1) {
        k = 31;
        j++;
      }// fim do if

      if (quadros.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      }// fim do if
      k--;
    } // fim do for

    int checar = ManipularBits
        .checarBytesOcupados(quadroControleDeErro[quadroControleDeErro.length - 1]);
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    }// fim do if

    CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro = posicaoQuadros;
    return quadroControleDeErro;
  }// fim do metodo AdicionarControleDeErroBitParidadePar
 
  /* ***************************************************************
  * Metodo: adicionarControleDeErroBitParidadeImpar
  * Funcao: Metodo que adiciona o controle de erro bit paridade impar
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public static int[] adicionarControleDeErroBitParidadeImpar(int quadro[]) {
    ArrayList<Integer> posicaoQuadros = new ArrayList<Integer>();
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    int numerosParidade = 0;

    int quantidade = 0;
    int y = 0;

    for (int i = 0; i < quadro.length; i++) {
      for (int x = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; x >= 0; x--) {
        int bitLido = ManipularBits.lerBit(quadro[i], x);
        quadros.add(bitLido);
        quantidade++;

        if (bitLido == 1) {
          numerosParidade++;
        } // fim do if

        if (y < CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.size()) {
          if (quantidade == CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(y)) {
            posicaoQuadros.add(quadros.size());

            if (numerosParidade % 2 == 0) {
              quadros.add(1);
            } else {
              quadros.add(0);
            } // fim do if
            numerosParidade = 0;
            y++;
          } // fim do if
        } // fim do if
      } // fim do for
    } // fim do for

    //! funcao para transformar arraylist em int[]
    int[] quadroControleDeErro = new int[(int) Math.ceil((double) quadros.size() / 32)];

    int k = 31;
    int j = 0;
    for (int i = 0; i < quadros.size(); i++) {
      if (k == -1) {
        k = 31;
        j++;
      }// fim do if

      if (quadros.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      }// fim do if
      k--;
    } // fim do for

    int checar = ManipularBits
        .checarBytesOcupados(quadroControleDeErro[quadroControleDeErro.length - 1]);
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } // fim do if

    CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro = posicaoQuadros;
    return quadroControleDeErro;
  } // fim do metodo AdicionarControleDeErroBitParidadeImpar
 
  /* ***************************************************************
  * Metodo: adicionarControleDeErroCRC
  * Funcao: Metodo que adiciona o controle de erro CRC
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public static int[] adicionarControleDeErroCRC(int quadro[]) {
    ArrayList<Integer> posicaoQuadros = new ArrayList<Integer>();
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    String Polinomio = "100000100110000010001110110110111";
    StringBuilder quadroString = new StringBuilder();

    int quantidade = 0;
    int y = 0;

    for (int i = 0; i < quadro.length; i++) {
      for (int x = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; x >= 0; x--) {
        int bitLido = ManipularBits.lerBit(quadro[i], x);
        quadroString.append(bitLido);
        quantidade++;

        if (y < CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.size()) {
          if (quantidade == CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(y)) {
            quadroString.append("00000000000000000000000000000000"); //32 zeros
            String resto = CamadaEnlaceDadosTransmissora.encontrarResto(Polinomio, quadroString.toString());
            CamadaEnlaceDadosTransmissora.sobrepor(quadroString, resto);
            CamadaEnlaceDadosTransmissora.adicionarNumeros(quadroString, quadros);
            posicaoQuadros.add(quadros.size());
            quadroString = new StringBuilder();
            y++;
          } // fim do if
        }// fim do if
      } // fim do for
    } // fim do for

    //! funcao para transformar arraylist em int[]
    int[] quadroControleDeErro = new int[(int) Math.ceil((double) quadros.size() / 32)];

    int k = 31;
    int j = 0;
    for (int i = 0; i < quadros.size(); i++) {
      if (k == -1) {
        k = 31;
        j++;
      }// fim do if

      if (quadros.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      }// fim do if
      k--;
    } // fim do for

    int checar = ManipularBits
        .checarBytesOcupados(quadroControleDeErro[quadroControleDeErro.length - 1]);
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    }// fim do if

    CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro = posicaoQuadros;
    return quadroControleDeErro;
  }// fim do metodo AdicionarControleDeErroCRC
  
  /* ***************************************************************
  * Metodo: adicionarControleDeErroCodigoDeHamming
  * Funcao: Metodo que adiciona o controle de erro codigo de hamming
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public static int[] adicionarControleDeErroCodigoDeHamming(int quadro[]) {
    ArrayList<Integer> posicaoQuadros = new ArrayList<Integer>();
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadrosHamming = new ArrayList<Integer>();
    int posicao = 1;

    int quantidade = 0;
    int y = 0;
    posicao = 1;

    for (int i = 0; i < quadro.length; i++) {
      for (int x = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; x >= 0; x--) {
        int bitLido = ManipularBits.lerBit(quadro[i], x);
        if ((posicao & (posicao - 1)) == 0 && posicao != 0) {
          // O numero e uma potencia de 2
          while ((posicao & (posicao - 1)) == 0 && posicao != 0) {
            quadros.add(5);
            posicao++;
          }// fim do while
          quadros.add(bitLido);
          posicao++;
        } else {
          // O numero nao e uma potencia de 2
          quadros.add(bitLido);
          posicao++;
        }// fim do if
        quantidade++;

        if (y < CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.size()) {
          if (quantidade == CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(y)) {
            ArrayList<ArrayList<Integer>> resultadoK = CamadaEnlaceDadosTransmissora.calcularPotencias(quadros);
            ArrayList<ArrayList<Integer>> posicoesParidade =
                    CamadaEnlaceDadosTransmissora.criarArrayListDePosicoes(resultadoK);

            CamadaEnlaceDadosTransmissora.atualizarArrayList(posicoesParidade, quadros);

            quadrosHamming.addAll(quadros);
            posicaoQuadros.add(quadrosHamming.size());
            posicao = 1;
            quadros.clear();
            y++;
          } // fim do if
        }// fim do if
      } // fim do for
    } // fim do for

    //! funcao para transformar arraylist em int[]
    int[] quadroControleDeErro = new int[(int) Math.ceil((double) quadrosHamming.size() / 32)];

    int k = 31;
    int j = 0;
    for (int i = 0; i < quadrosHamming.size(); i++) {
      if (k == -1) {
        k = 31;
        j++;
      }// fim do if

      if (quadrosHamming.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      }
      k--;
    } // fim do for

    int checar = ManipularBits
        .checarBytesOcupados(quadroControleDeErro[quadroControleDeErro.length - 1]);
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    }// fim do if

    CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro = posicaoQuadros;
    return quadroControleDeErro;
  } // fim do metodo AdicionarControleDeErroCodigoDeHamming
} // fim da classe CamadaFisicaTransmissora
