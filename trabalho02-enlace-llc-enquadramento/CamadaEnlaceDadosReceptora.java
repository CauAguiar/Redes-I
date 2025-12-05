/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 25/04/2024
* Ultima alteracao.: 05/05/2024
* Nome.............: CamadaEnlaceDadosReceptora.java
* Funcao...........: Classe que implementa a camada de enlace de dados receptora.
*************************************************************** */

import java.util.Arrays;
import javafx.application.Platform;

public class CamadaEnlaceDadosReceptora {
  private CamadaDeAplicacaoReceptora cdar;
  public static int tipoDeEnquadramento = 0;

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptora
  * Funcao: Metodo que implementa a camada de enlace de dados receptora.
  * Parametros: int quadro[]
  * Retorno: void
  *************************************************************** */
  public void camadaEnlaceDadosReceptora(int quadro[]) {
    StringBuilder sb = new StringBuilder();
    sb.append("┏┓        ┓    ┓   ┏┓  ┓      ┳┓\n");
    sb.append("┃ ┏┓┏┳┓┏┓┏┫┏┓ ┏┫┏┓ ┣ ┏┓┃┏┓┏┏┓ ┣┫┏┓┏┏┓┏┓╋┏┓┏┓┏┓\n");
    sb.append("┗┛┗┻┛┗┗┗┻┗┻┗┻ ┗┻┗  ┗┛┛┗┗┗┻┗┗  ┛┗┗ ┗┗ ┣┛┗┗┛┛ ┗┻\n");

    Platform.runLater(() -> {
      Principal.areaDeTextoReceber.appendText("\n\n" + sb.toString());
    }); // fim do runLater

    int[] quadroEnquadramento = camadaEnlaceDadosReceptoraEnquadramento(quadro);
    int[] quadroControleDeErro = camadaEnlaceDadosReceptoraControleDeErro(quadroEnquadramento);
    int[] quadroControleDeFluxo = camadaEnlaceDadosReceptoraControleDeFluxo(quadroControleDeErro);

    cdar = new CamadaDeAplicacaoReceptora();
    cdar.camadaDeAplicacaoReceptora(quadroControleDeFluxo);
  }//fim do metodo camadaEnlaceDadosReceptora

  public int[] camadaEnlaceDadosReceptoraEnquadramento(int quadro[]) {
    int quadroDesenquadrado[] = null;
    switch (tipoDeEnquadramento) {
      case 0: //contagem de caracteres
        quadroDesenquadrado = CamadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber
              .appendText("\n" + "Desenquadramento: Contagem de Caracteres" + "\n");
        }); // fim do runLater
        break;
      case 1: //insercao de bytes
        quadroDesenquadrado = CamadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber
              .appendText("\n" + "Desenquadramento: Insercao de Bytes" + "\n");
        }); // fim do runLater
        break;
      case 2: //insercao de bits
        quadroDesenquadrado = CamadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber
              .appendText("\n" + "Desenquadramento: Insercao de Bits" + "\n");
        }); // fim do runLater

        break;
      case 3: //violacao da camada fisica
        quadroDesenquadrado = CamadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica(quadro);
        break;
    }//fim do switch/case

    if (tipoDeEnquadramento != 3) {
      for (int i = 0; i < quadroDesenquadrado.length; i++) {
        int num = quadroDesenquadrado[i];
        int posicao = i;
        try {
          Thread.sleep(500);
        } catch (InterruptedException e) {
          e.printStackTrace();
        } // fim do try/catch
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber.appendText("\n" + "Quadro Desenquadrado" + "[" + posicao
              + "]" + ": " + ManipularBits.mostrarBits(num));
        }); // fim do runLater
      } // fim do for
    }//fim do if
    return quadroDesenquadrado;
  }//fim do metodo camadaEnlaceDadosReceptoraEnquadramento

  /* ***************************************************************
  * Metodo: CamadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres
  * Funcao: Metodo que implementa o desenquadramento por contagem de caracteres.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] CamadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres(int quadro[]) {
    int somaBytes = 0;

    for (int i = 0; i < quadro.length; i++) {
      somaBytes += ManipularBits.checarBytesOcupados(quadro[i]);
      somaBytes -= 1;
    } // fim do for

    int[] quadroDesenquadrado = new int[(int) Math.ceil((double) somaBytes / 4)];

    int j = 0;
    int pos = 0;
    int k = 0;

    while (j < quadro.length) {
      if (pos == 4) {
        pos = 0;
      }//fim do if
      int[] deslocamentos = {31, 23, 15, 7};
      int contador = 0;
      int caractere = ManipularBits.lerBits(quadro[j], deslocamentos[pos], 8);
      while (caractere == 0) {
        if (pos == 4) {
          pos = 0;
        }//fim do if
        caractere = ManipularBits.lerBits(quadro[j], deslocamentos[pos], 8);
        if (caractere != 0) {
          break;
        }//fim do if
        pos++;
      }//fim do while
      quadro[j] =
          ManipularBits.zerarBytes(quadro[j], (deslocamentos[pos] + 1) - 8, deslocamentos[pos] + 1);
      pos++;
      int numeroAscii = Character.getNumericValue((char) caractere);

      while (contador < (numeroAscii - 1)) {
        while (ManipularBits.checarBytesOcupados(quadro[j]) != 0 && contador < (numeroAscii - 1)) {
          if (pos == 4) {
            pos = 0;
          }//fim do if

          int numero = ManipularBits.lerBits(quadro[j], deslocamentos[pos], 8);
          while (numero == 0) {
            if (pos == 4) {
              pos = 0;
            }//fim do if
            numero = ManipularBits.lerBits(quadro[j], deslocamentos[pos], 8);
            if (numero != 0) {
              break;
            }//fim do if
            pos++;
          }//fim do while

          quadroDesenquadrado[k] = ManipularBits.inserirBitsPos(quadroDesenquadrado[k], numero, 0);
          quadro[j] = ManipularBits.zerarBytes(quadro[j], (deslocamentos[pos] + 1) - 8,
              deslocamentos[pos] + 1);

          if (ManipularBits.checarBytesOcupados(quadroDesenquadrado[k]) != 4) {
            quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 8);
          }//fim do if

          if (ManipularBits.checarBytesOcupados(quadroDesenquadrado[k]) == 4) {
            k++;
          }//fim do if
          contador++;
          pos++;
        }//fim do while

        j++;
      }//fim do while
      contador = 0;
    }//fim do while

    if (ManipularBits.checarBytesOcupados(quadroDesenquadrado[quadroDesenquadrado.length - 1]) != 4
        && (ManipularBits.lerBits(quadroDesenquadrado[quadroDesenquadrado.length - 1], 7,
            8) == 0)) {
      quadroDesenquadrado[quadroDesenquadrado.length - 1] =
          ManipularBits.deslocarParaDireita(quadroDesenquadrado[quadroDesenquadrado.length - 1], 8);
    }//fim do if

    return quadroDesenquadrado;
  }//fim do metodo camadaEnlaceDadosReceptoraContagemDeCaracteres

  /* ***************************************************************
  * Metodo: CamadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes
  * Funcao: Metodo que implementa o desenquadramento por insercao de bytes.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] CamadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes(int quadro[]) {
    int flag = 16;
    int esc = 27;

    int[] quadroAux = new int[quadro.length * 4];

    int j = 0;
    boolean escape = false;
    int[] deslocamentos = {31, 23, 15, 7};

    for (int i = 0; i < quadro.length; i++) {
      for (int k = 0; k < 4; k++) {
        int numero = ManipularBits.lerBits(quadro[i], deslocamentos[k], 8);
        if (numero != 0) {
          if (numero == flag) {
            if (escape == true) {
              quadroAux[j] = flag;
              j++;
              escape = false;
            }//fim do if
          } else if (numero == esc) {
            if (escape == true) {
              quadroAux[j] = esc;
              j++;
              escape = false;
            } else {
              escape = true;
            }//fim do if
          } else {
            quadroAux[j] = numero;
            j++;
          }//fim do if
        }//fim do if
      }//fim do for
    }//fim do for

    quadroAux = removerElementosVazios(quadroAux);

    int[] quadroDesenquadrado = new int[(int) Math.ceil((double) quadroAux.length / 4)];

    int k = 0;

    for (int i = 0; i < quadroAux.length; i++) {
      if (ManipularBits.checarBytesOcupados(quadroDesenquadrado[k]) == 4) {
        k++;
      }//fim do if

      quadroDesenquadrado[k] = ManipularBits.inserirBitsPos(quadroDesenquadrado[k], quadroAux[i], 0);

      if (ManipularBits.checarBytesOcupados(quadroDesenquadrado[k]) != 4) {
        quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 8);
      }//fim do if
    }//fim do for

    if (ManipularBits.checarBytesOcupados(quadroDesenquadrado[quadroDesenquadrado.length - 1]) != 4
        && (ManipularBits.lerBits(quadroDesenquadrado[quadroDesenquadrado.length - 1], 7, 8) == 0)) {
      quadroDesenquadrado[quadroDesenquadrado.length - 1] =
          ManipularBits.deslocarParaDireita(quadroDesenquadrado[quadroDesenquadrado.length - 1], 8);
    }//fim do if

    return quadroDesenquadrado;

  }//fim do metodo camadaEnlaceDadosReceptoraInsercaoDeBytes

  /* ***************************************************************
  * Metodo: CamadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits
  * Funcao: Metodo que implementa o desenquadramento por insercao de bits.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] CamadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits(int quadro[]) {
    int[] quadroDesenquadrado = new int[quadro.length / 2 + 1];

    int contador = 0;
    int k = 0;
    int pos = 0;
    boolean zero = false;
    int zeros = 0;
    int posicaoByte = 0;

    for (int i = 0; i < quadro.length; i++) {
      if (ManipularBits.posicaoByteEsquerdo(quadro[i]) != 0) {
        posicaoByte = (ManipularBits.posicaoByteEsquerdo(quadro[i]) * 8);
      } else {
        posicaoByte = 8;
      } //fim do if
      for (int j = posicaoByte - 1; j >= 0; j--) {
        if (ManipularBits.lerBit(quadro[i], j) == 1) {
          quadroDesenquadrado[k] = ManipularBits.adicionarBit1(quadroDesenquadrado[k], 0);
          if (pos != 31 && (i != quadro.length - 1 || j != 0)) {
            quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
          } //fim do if
          pos++;
          if (pos == 32) {
            k++;
            if (k == quadroDesenquadrado.length) {
              quadroDesenquadrado =
                  Arrays.copyOf(quadroDesenquadrado, quadroDesenquadrado.length + 1);
            } //fim do if
            pos = 0;
          } //fim do if

          contador++;

          if (contador == 5) {
            if (j - 1 != -1) {
              if (ManipularBits.lerBit(quadro[i], j - 1) == 0) {
                zeros++;
                zero = true;
                contador = 0;
              } else {
                contador = 1;
              } //fim do if
            } else {
              if (i + 1 != quadro.length) {
                if (ManipularBits.lerBit(quadro[i + 1], (ManipularBits.posicaoByteEsquerdo(quadro[i + 1]) * 8) - 1) == 0) {
                  zeros++;
                  zero = true;
                  contador = 0;
                } else {
                  contador = 1;
                } //fim do if
              } //fim do if
            } //fim do if
          } //fim do if
        } else {
          if (zero == false) {
            quadroDesenquadrado[k] = ManipularBits.adicionarBit0(quadroDesenquadrado[k], 0);
            if (pos != 31 && (i != quadro.length - 1 || j != 0)) {
              quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
            } //fim do if
            pos++;

            if (pos == 32) {
              k++;
              if (k == quadroDesenquadrado.length) {
                quadroDesenquadrado =
                    Arrays.copyOf(quadroDesenquadrado, quadroDesenquadrado.length + 1);
              } //fim do if
              pos = 0;
            } //fim do if
            contador = 0;
          } else {
            zero = false;
          } //fim do if
        } //fim do if
      } //fim do for
    } //fim do for

    if (zeros != 0 && ((zeros % 8) != 0)) {
      quadroDesenquadrado[quadroDesenquadrado.length - 1] = ManipularBits.deslocarParaDireita(
          quadroDesenquadrado[quadroDesenquadrado.length - 1], (8 - (zeros % 8)));
    } //fim do if

    int flag = 126;

    int[] quadroAux = new int[quadroDesenquadrado.length * 4];

    int j = 0;
    int[] deslocamentos = {31, 23, 15, 7};

    for (int i = 0; i < quadroDesenquadrado.length; i++) {
      for (int m = 0; m < 4; m++) {
        int numero = ManipularBits.lerBits(quadroDesenquadrado[i], deslocamentos[m], 8);
        if (numero != 0) {
          if (numero != flag) {
            quadroAux[j] = numero;
            j++;
          } //fim do if
        } //fim do if
      } //fim do for
    } //fim do for

    quadroAux = removerElementosVazios(quadroAux);

    int[] quadroDesenquadradoFinal = new int[(int) Math.ceil((double) quadroAux.length / 4)];

    int y = 0;

    for (int i = 0; i < quadroAux.length; i++) {
      if (ManipularBits.checarBytesOcupados(quadroDesenquadradoFinal[y]) == 4) {
        y++;
      } //fim do if

      quadroDesenquadradoFinal[y] = ManipularBits.inserirBitsPos(quadroDesenquadradoFinal[y], quadroAux[i], 0);

      if (ManipularBits.checarBytesOcupados(quadroDesenquadradoFinal[y]) != 4) {
        quadroDesenquadradoFinal[y] = ManipularBits.deslocarParaEsquerda(quadroDesenquadradoFinal[y], 8);
      } //fim do if
    } //fim do for

    if (ManipularBits.checarBytesOcupados(quadroDesenquadradoFinal[quadroDesenquadradoFinal.length - 1]) != 4
        && (ManipularBits.lerBits(quadroDesenquadradoFinal[quadroDesenquadradoFinal.length - 1], 7, 8) == 0)) {
      quadroDesenquadradoFinal[quadroDesenquadradoFinal.length - 1] =
      ManipularBits.deslocarParaDireita(quadroDesenquadradoFinal[quadroDesenquadradoFinal.length - 1], 8);
    } //fim do if

    return quadroDesenquadradoFinal;

  }//fim do metodo camadaEnlaceDadosReceptoraInsercaoDeBits

  /* ***************************************************************
  * Metodo: CamadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica
  * Funcao: Metodo que implementa o desenquadramento por violacao da camada fisica.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] CamadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica(int quadro[]) {
    //Realizado na Camada Fisica
    return quadro;
  }//fim do metodo camadaEnlaceDadosReceptoraViolacaoDaCamadaFisica

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErro
  * Funcao: Metodo que implementa o controle de erro da camada de enlace de dados receptora.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosReceptoraControleDeErro(int quadro[]) {
    return quadro;
  }//fim do metodo camadaEnlaceDadosReceptoraControleDeErro

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeFluxo
  * Funcao: Metodo que implementa o controle de fluxo da camada de enlace de dados receptora.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosReceptoraControleDeFluxo(int quadro[]) {
    return quadro;
  }//fim do metodo camadaEnlaceDadosReceptoraControleDeFluxo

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
      }//fim do if
    }//fim do for

    // Criar um novo array com tamanho igual ao numero de elementos nao vazios
    int[] novoArray = new int[contador];

    // Copiar os elementos nao vazios para o novo array
    int indice = 0;
    for (int i = 0; i < array.length; i++) {
      if (array[i] != 0) {
        novoArray[indice++] = array[i];
      }//fim do if
    }//fim do for
    return novoArray;
  }//fim do metodo removerElementosVazios
}//fim da classe CamadaEnlaceDadosReceptora
