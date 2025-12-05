/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 25/04/2024
* Ultima alteracao.: 05/05/2024
* Nome.............: CamadaEnlaceDadosTransmissora.java
* Funcao...........: Classe que implementa a camada de enlace de dados transmissora.
*************************************************************** */

import java.util.ArrayList;
import java.util.Arrays;
import javafx.application.Platform;

public class CamadaEnlaceDadosTransmissora {
  private CamadaFisicaTransmissora cft;
  public static int tipoDeEnquadramento = 0;

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissora
  * Funcao: Metodo que implementa a camada de enlace de dados transmissora.
  * Parametros: int quadro[]
  * Retorno: void
  *************************************************************** */
  public void camadaEnlaceDadosTransmissora(int quadro[]) {
    StringBuilder sb = new StringBuilder();
    sb.append("┏┓        ┓    ┓   ┏┓  ┓      ┏┳┓          •\n");
    sb.append("┃ ┏┓┏┳┓┏┓┏┫┏┓ ┏┫┏┓ ┣ ┏┓┃┏┓┏┏┓  ┃ ┏┓┏┓┏┓┏┏┳┓┓┏┏┏┓┏┓┏┓\n");
    sb.append("┗┛┗┻┛┗┗┗┻┗┻┗┻ ┗┻┗  ┗┛┛┗┗┗┻┗┗   ┻ ┛ ┗┻┛┗┛┛┗┗┗┛┛┗┛┛ ┗┻\n");

    Platform.runLater(() -> {
      Principal.areaDeTextoEnviar.appendText("\n\n" + sb.toString());
    }); // fim do runLater


    int[] quadroEnquadramento = camadaEnlaceDadosTransmissoraEnquadramento(quadro);
    int[] quadroControleDeErro = camadaEnlaceDadosTransmissoraControleDeErro(quadroEnquadramento);
    int[] quadroControleDeFluxo =
        camadaEnlaceDadosTransmissoraControleDeFluxo(quadroControleDeErro);

    cft = new CamadaFisicaTransmissora();
    cft.camadaFisicaTransmissora(quadroControleDeFluxo);
  } // fim do metodo camadaEnlaceDadosTransmissora


  public int[] camadaEnlaceDadosTransmissoraEnquadramento(int quadro[]) {
    int[] quadroEnquadrado = null;
    switch (tipoDeEnquadramento) {
      case 0: // contagem de caracteres
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar
              .appendText("\n" + "Enquadramento: Contagem de Caracteres" + "\n");
        }); // fim do runLater
        break;
      case 1: // insercao de bytes
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBytes(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar.appendText("\n" + "Enquadramento: Insercao de Bytes" + "\n");
        }); // fim do runLater

        break;
      case 2: // insercao de bits
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoEnviar.appendText("\n" + "Enquadramento: Insercao de Bits" + "\n");
        }); // fim do runLater

        break;
      case 3: // violacao da camada fisica
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoViolacaoDaCamadaFisica(quadro);
        break;
    }// fim do switch/case

    if (tipoDeEnquadramento != 3) {
      for (int i = 0; i < quadroEnquadrado.length; i++) {
        int num = quadroEnquadrado[i];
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

    return quadroEnquadrado;
  }// fim do metodo camadaEnlaceTransmissoraEnquadramento

  public int[] camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres(int quadro[]) {
    int somaBytes = 0;

    for (int i = 0; i < quadro.length; i++) {
      somaBytes += ManipularBits.checarBytesOcupados(quadro[i]);
    }// fim do for

    int resto = 0;
    int numResto = 0;
    int quatro = 52;
    int tres = 51;
    int dois = 50;


    switch (somaBytes % 3) {
      case 1:
        resto = dois;
        numResto = 1;
        break;
      case 2:
        resto = tres;
        numResto = 2;
        break;
      case 0:
        resto = quatro;
        numResto = 3;
        break;

      default:
        System.out.println("Erro: Tamanho do quadro invalido");
        break;
    }// fim do switch/case

    int[] quadroEnquadrado = new int[(int) Math.ceil((double) somaBytes / 3)];

    ArrayList<Integer> bytes = new ArrayList<Integer>();
    int j = 0;

    for (int i = 0; i < quadro.length; i++) {
      int[] deslocamentos = {31, 23, 15, 7};

      for (int deslocamento : deslocamentos) {
        int numero = ManipularBits.lerBits(quadro[i], deslocamento, 8);
        if (numero != 0) {
          bytes.add(numero);
        }// fim do if
      }// fim do for

      while (ManipularBits.checarBytesOcupados(quadroEnquadrado[j]) < 3 && !bytes.isEmpty()) {
        quadroEnquadrado[j] = ManipularBits.inserirBitsPos(quadroEnquadrado[j], bytes.get(0), 0);
        bytes.remove(0);
        if (ManipularBits.checarBytesOcupados(quadroEnquadrado[j]) != 3 && !bytes.isEmpty()) {
          quadroEnquadrado[j] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[j], 8);
        }// fim do if
      }// fim do while
      j++;

      while (ManipularBits
          .checarBytesOcupados(quadroEnquadrado[quadroEnquadrado.length - 1]) != numResto
          && !bytes.isEmpty()) {
        if (ManipularBits.checarBytesOcupados(quadroEnquadrado[j]) == 3) {
          j++;
        }// fim do if
        quadroEnquadrado[j] = ManipularBits.inserirBitsPos(quadroEnquadrado[j], bytes.get(0), 0);
        bytes.remove(0);
        if (ManipularBits
            .checarBytesOcupados(quadroEnquadrado[quadroEnquadrado.length - 1]) != numResto
            && ManipularBits.checarBytesOcupados(quadroEnquadrado[j]) != 3) {
          quadroEnquadrado[j] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[j], 8);
        }// fim do if
      }// fim do while
    }// fim do for

    for (int i = 0; i < quadroEnquadrado.length; i++) {
      if (i != quadroEnquadrado.length - 1) {
        quadroEnquadrado[i] = ManipularBits.inserirBitsPos(quadroEnquadrado[i], 52, 24);
      } else {
        quadroEnquadrado[i] = ManipularBits.inserirBitsPos(quadroEnquadrado[i], resto,
            (ManipularBits.checarBytesOcupados(quadroEnquadrado[i]) * 8));
      }// fim do if
    }// fim do for
    return quadroEnquadrado;
  }// fim do metodo camadaEnlaceDadosTransmissoraContagemDeCaracteres

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBytes
  * Funcao: Metodo que implementa o enquadramento por insercao de bytes.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBytes(int quadro[]) {
    int flag = 16;
    int esc = 27;

    int somaBytes = 0;

    for (int i = 0; i < quadro.length; i++) {
      somaBytes += ManipularBits.checarBytesOcupados(quadro[i]);
    }// fim do for

    for (int i = 0; i < quadro.length; i++) {
      for (int j = 0; j < ManipularBits.checarBytesOcupados(quadro[i]); j++) {
        if (ManipularBits.lerBits(quadro[i], ((j + 1) * 8) - 1, 8) == flag) {
          somaBytes++;
        }// fim do if
        if (ManipularBits.lerBits(quadro[i], ((j + 1) * 8) - 1, 8) == esc) {
          somaBytes++;
        }// fim do if
      }// fim do for
    }// fim do for

    int[] quadroEnquadrado = new int[(int) Math.ceil((double) somaBytes * 2)];
    int[] quadroAux = new int[somaBytes * 4];

    int j = 0;
    boolean contador = false;
    int[] deslocamentos = {31, 23, 15, 7};

    for (int i = 0; i < quadro.length; i++) {
      for (int k = 0; k < 4; k++) {
        int numero = ManipularBits.lerBits(quadro[i], deslocamentos[k], 8);
        if (numero != 0) {
          if (numero == flag) {
            if (contador == true) {
              quadroAux[j] = flag;
              j++;
              contador = false;
            }// fim do if
            quadroAux[j] = flag;
            j++;
            quadroAux[j] = esc;
            j++;
            quadroAux[j] = flag;
            j++;
            quadroAux[j] = flag;
            j++;
          } else if (numero == esc) {
            if (contador == true) {
              quadroAux[j] = flag;
              j++;
              contador = false;
            }// fim do if
            quadroAux[j] = flag;
            j++;
            quadroAux[j] = esc;
            j++;
            quadroAux[j] = esc;
            j++;
            quadroAux[j] = flag;
            j++;
          } else {
            if (contador == false) {
              quadroAux[j] = flag;
              j++;
              contador = true;
            }// fim do if

            quadroAux[j] = numero;
            j++;

            if (j % 4 == 0 && contador == true) {
              contador = false;
              quadroAux[j] = flag;
              j++;
            }// fim do if
          }// fim do if
        }// fim do if
      }// fim do for
    }// fim do for

    if (quadroAux[j - 1] != flag) {
      quadroAux[j] = flag;
    }// fim do if

    quadroAux = removerElementosVazios(quadroAux);

    int k = 0;

    for (int i = 0; i < quadroAux.length; i++) {
      if (ManipularBits.checarBytesOcupados(quadroEnquadrado[k]) == 4) {
        k++;
      }// fim do if

      quadroEnquadrado[k] = ManipularBits.inserirBitsPos(quadroEnquadrado[k], quadroAux[i], 0);

      if (ManipularBits.checarBytesOcupados(quadroEnquadrado[k]) != 4) {
        quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 8);
      }// fim do if
    }// fim do for

    quadroEnquadrado = removerElementosVazios(quadroEnquadrado);

    if (ManipularBits.checarBytesOcupados(quadroEnquadrado[quadroEnquadrado.length - 1]) != 4
        && (ManipularBits.lerBits(quadroEnquadrado[quadroEnquadrado.length - 1], 7, 8) == 0)) {
      quadroEnquadrado[quadroEnquadrado.length - 1] =
          ManipularBits.deslocarParaDireita(quadroEnquadrado[quadroEnquadrado.length - 1], 8);
    }// fim do if

    return quadroEnquadrado;
  }// fim do metodo camadaEnlaceDadosTransmissoraInsercaoDeBytes

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits
  * Funcao: Metodo que implementa o enquadramento por insercao de bits.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits(int quadro[]) {
    int[] quadroEnquadrado = new int[quadro.length / 2 + 1];

    int contador = 0;
    int k = 0;
    int pos = 0;
    int zeros = 0;
    int bits = 0;

    for (int i = 0; i < quadro.length; i++) {
      if (i == 0) {
        quadroEnquadrado[k] = ManipularBits.inserirBitsPos(quadroEnquadrado[k], 126, 0); // 01111110 flag
        quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
        pos = 8;
      } // fim do if

      for (int j = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; j >= 0; j--) {
        if (k == quadroEnquadrado.length - 1) {
          bits++;
        }// fim do if
        if (pos == (24 + (zeros))) {
          contador = 0;

          for (int l = 0; l < 8; l++) {
            if (pos == 32) {
              k++;
              if (k == quadroEnquadrado.length) {
                quadroEnquadrado = Arrays.copyOf(quadroEnquadrado, quadroEnquadrado.length + 1);
                bits = 0;
              }// fim do if
              pos = 0;
            } // fim do if

            if (k == quadroEnquadrado.length - 1) {
              bits++;
            }// fim do if

            if (l == 0) { // 01111110 flag
              quadroEnquadrado[k] = ManipularBits.adicionarBit0(quadroEnquadrado[k], 0);
            } else if (l == 7) {
              quadroEnquadrado[k] = ManipularBits.adicionarBit0(quadroEnquadrado[k], 0);
            } else {
              quadroEnquadrado[k] = ManipularBits.adicionarBit1(quadroEnquadrado[k], 0);
            } // fim do if

            if (pos != 31) {
              quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
            } // fim do if
            pos++;

            if (pos == 32) {
              k++;
              if (k == quadroEnquadrado.length) {
                quadroEnquadrado = Arrays.copyOf(quadroEnquadrado, quadroEnquadrado.length + 1);
                bits = 0;
              }// fim do if
              pos = 0;
            } // fim do if
          } // fim do for
        }// fim do if

        if (ManipularBits.lerBit(quadro[i], j) == 1) {
          quadroEnquadrado[k] = ManipularBits.adicionarBit1(quadroEnquadrado[k], 0);
          contador++;
          if (pos != 31 && ((i != quadro.length - 1 || j != 0) || contador == 5)) {
            quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
          } // fim do if
          pos++;
          if (pos == 32) {
            k++;
            if (k == quadroEnquadrado.length) {
              quadroEnquadrado = Arrays.copyOf(quadroEnquadrado, quadroEnquadrado.length + 1);
              bits = 0;
            } // fim do if
            pos = 0;
          } // fim do if

          if (contador == 5) {
            if (k == quadroEnquadrado.length - 1) {
              bits++;
            } // fim do if

            zeros++;
            quadroEnquadrado[k] = ManipularBits.adicionarBit0(quadroEnquadrado[k], 0);
            if (pos != 31 && (i != quadro.length - 1 || j != 0)) {
              quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
            } // fim do if

            pos++;
            if (pos == 32) {
              k++;
              if (k == quadroEnquadrado.length) {
                quadroEnquadrado = Arrays.copyOf(quadroEnquadrado, quadroEnquadrado.length + 1);
                bits = 0;
              } // fim do if
              pos = 0;
            } // fim do if
            contador = 0;
          } // fim do if
        } else {
          quadroEnquadrado[k] = ManipularBits.adicionarBit0(quadroEnquadrado[k], 0);
          if (pos != 31 && (i != quadro.length - 1 || j != 0)) {
            quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
          } // fim do if
          pos++;

          if (pos == 32) {
            k++;
            if (k == quadroEnquadrado.length) {
              quadroEnquadrado = Arrays.copyOf(quadroEnquadrado, quadroEnquadrado.length + 1);
              bits = 0;
            } // fim do if
            pos = 0;
          } // fim do if
          contador = 0;
        } // fim do if
      } // fim do for

      if (i == quadro.length - 1) {
        quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
        //bits--;
        for (int l = 0; l < 8; l++) {
          if (pos == 32) {
            k++;
            if (k == quadroEnquadrado.length) {
              quadroEnquadrado = Arrays.copyOf(quadroEnquadrado, quadroEnquadrado.length + 1);
              bits = 0;
            } // fim do if
            pos = 0;
          } // fim do if

          if (k == quadroEnquadrado.length - 1) {
            bits++;
          } // fim do if

          if (l == 0) { // 01111110 flag
            quadroEnquadrado[k] = ManipularBits.adicionarBit0(quadroEnquadrado[k], 0);
          } else if (l == 7) {
            quadroEnquadrado[k] = ManipularBits.adicionarBit0(quadroEnquadrado[k], 0);
          } else {
            quadroEnquadrado[k] = ManipularBits.adicionarBit1(quadroEnquadrado[k], 0);
          } // fim do if

          if (pos != 31 && l != 7) {
            quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
          } // fim do if

          pos++;

          if (pos == 32) {
            k++;
            if (k == quadroEnquadrado.length) {
              quadroEnquadrado = Arrays.copyOf(quadroEnquadrado, quadroEnquadrado.length + 1);
              bits = 0;
            } // fim do if
            pos = 0;
          } // fim do if
        } // fim do for
      } // fim do if
    } // fim do for

    if (pos > 23 && pos <= 31 && (int) Math.ceil((double) bits / 8) == 4) {
      while (pos <= 31) {
        if (pos != 32) {
          quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
        } // fim do if
        pos++;

      } // fim do while
    } else if (pos > 15 && pos <= 23 && (int) Math.ceil((double) bits / 8) == 3) {
      while (pos <= 23) {
        if (pos != 24) {
          quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
        } // fim do if
        pos++;
      } // fim do while
    } else if (pos > 7 && pos <= 15 && (int) Math.ceil((double) bits / 8) == 2) {
      while (pos <= 15) {
        if (pos != 16) {
          quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
        } // fim do if
        pos++;
      } // fim do while
    } else if (pos <= 7 && (int) Math.ceil((double) bits / 8) == 1) {
      while (pos <= 7) {
        if (pos != 8) {
          quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
        } // fim do if
        pos++;
      } // fim do while
    } // fim do if

    return quadroEnquadrado;
  }// fim do metodo camadaEnlaceDadosTransmissoraInsercaoDeBits

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoViolacaoDaCamadaFisica
  * Funcao: Metodo que implementa o enquadramento por violacao da camada fisica.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosTransmissoraEnquadramentoViolacaoDaCamadaFisica(int quadro[]) {
    // Implementacao realizada na camada fisica
    return quadro;
  }// fim do metodo camadaEnlaceDadosTransmissoraViolacaoDaCamadaFisica

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErro
  * Funcao: Metodo que implementa o controle de erro da camada de enlace de dados transmissora.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosTransmissoraControleDeErro(int quadro[]) {
    // algum codigo aqui
    return quadro;
  }// fim do metodo camadaEnlaceDadosTransmissoraControleDeErro

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeFluxo
  * Funcao: Metodo que implementa o controle de fluxo da camada de enlace de dados transmissora.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosTransmissoraControleDeFluxo(int quadro[]) {
    // algum codigo aqui
    return quadro;
  }// fim do metodo camadaEnlaceDadosTransmissoraControleDeFluxo

  /* ***************************************************************
  * Metodo: removerElementosVazios
  * Funcao: Metodo que remove os elementos vazios de um array.
  * Parametros: int array[]
  * Retorno: int[]
  *************************************************************** */
  public static int[] removerElementosVazios(int[] array) {
    // Contar o numero de elementos nao vazios
    int contador = 0;
    for (int i = 0; i < array.length; i++) {
      if (array[i] != 0) {
        contador++;
      }// fim do if
    }// fim do for

    // Criar um novo array com tamanho igual ao numero de elementos nao vazios
    int[] novoArray = new int[contador];

    // Copiar os elementos nao vazios para o novo array
    int indice = 0;
    for (int i = 0; i < array.length; i++) {
      if (array[i] != 0) {
        novoArray[indice++] = array[i];
      }// fim do if
    }// fim do for
    return novoArray;
  }// fim do metodo removerElementosVazios
}// fim da classe CamadaEnlaceDadosTransmissora
