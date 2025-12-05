/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 25/04/2024
* Ultima Alteracao.: 19/06/2024
* Nome.............: CamadaEnlaceDadosHost2.java
* Funcao...........: Classe que implementa a camada de enlace de dados receptora.
*************************************************************** */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Semaphore;
import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class CamadaEnlaceDadosHost2 {
  private CamadaDeAplicacaoHost2 cdar;
  public static int tipoDeEnquadramento = 0;
  public static int tipoDeControleDeErro = 0; //alterar de acordo com o teste
  public static boolean erro = false;
  static Map<Integer, ArrayList<Integer>> pacotesRecebidos = new HashMap<>();
  static ArrayList<Integer> ackPosicao = new ArrayList<>();
  static Semaphore fim = new Semaphore(0);
  static int ultimoNumDeSequenciaAceito = -1;
  static boolean ocorreuErroGeral = false;

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptora
  * Funcao: Metodo que implementa a camada de enlace de dados receptora.
  * Parametros: int quadro[]
  * Retorno: void
  *************************************************************** */
  public void camadaEnlaceDadosReceptora(int quadro[]) {
    erro = false;

    StringBuilder sb = new StringBuilder();
    sb.append("┏┓        ┓    ┓   ┏┓  ┓      ┳┓\n");
    sb.append("┃ ┏┓┏┳┓┏┓┏┫┏┓ ┏┫┏┓ ┣ ┏┓┃┏┓┏┏┓ ┣┫┏┓┏┏┓┏┓╋┏┓┏┓┏┓\n");
    sb.append("┗┛┗┻┛┗┗┗┻┗┻┗┻ ┗┻┗  ┗┛┛┗┗┗┻┗┗  ┛┗┗ ┗┗ ┣┛┗┗┛┛ ┗┻\n");

    Platform.runLater(() -> {
      Principal.areaDeTextoHost2.appendText("\n\n" + sb.toString());
    }); // fim do runLater


    if (CamadaEnlaceDadosHost1.tipoDeEnquadramento != 3) {
      camadaEnlaceDadosReceptoraControleDeFluxo(quadro);
    } else {
      if (cdar == null) {
        cdar = new CamadaDeAplicacaoHost2();
      }
      cdar.camadaDeAplicacaoReceptora(quadro);
    }
  }//fim do metodo camadaEnlaceDadosReceptora

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramento
  * Funcao: Metodo que implementa o enquadramento da camada de enlace de dados receptora.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosReceptoraEnquadramento(int quadro[]) {
    int quadroDesenquadrado[] = null;
    switch (tipoDeEnquadramento) {
      case 0: //contagem de caracteres
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n\n" + "Desenquadramento: Contagem de Caracteres" + "\n");
        }); // fim do runLater
        break;
      case 1: //insercao de bytes
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n\n" + "Desenquadramento: Insercao de Bytes" + "\n");
        }); // fim do runLater
        break;
      case 2: //insercao de bits
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n\n" + "Desenquadramento: Insercao de Bits" + "\n");
        }); // fim do runLater

        break;
      case 3: //violacao da camada fisica
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica(quadro);
        break;
    }//fim do switch/case

    if (tipoDeEnquadramento != 3) {
      for (int i = 0; i < quadroDesenquadrado.length; i++) {
        int num = quadroDesenquadrado[i];
        int posicao = i;
        try {
          Thread.sleep(20);
        } catch (InterruptedException e) {

        } // fim do try/catch
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n" + "Quadro Desenquadrado" + "[" + posicao + "]"
              + ": " + ManipularBits.mostrarBits(num));
        }); // fim do runLater
      } // fim do for
    } //fim do if
    return quadroDesenquadrado;
  }//fim do metodo camadaEnlaceDadosReceptoraEnquadramento

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres
  * Funcao: Metodo que implementa o desenquadramento por contagem de caracteres.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres(int quadro[]) {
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
      } //fim do if
      int[] deslocamentos = {31, 23, 15, 7};
      int contador = 0;
      int caractere = ManipularBits.lerBits(quadro[j], deslocamentos[pos], 8);
      while (caractere == 0) {
        if (pos == 4) {
          pos = 0;
        } //fim do if
        caractere = ManipularBits.lerBits(quadro[j], deslocamentos[pos], 8);
        if (caractere != 0) {
          break;
        } //fim do if
        pos++;
      } //fim do while
      quadro[j] =
          ManipularBits.zerarBytes(quadro[j], (deslocamentos[pos] + 1) - 8, deslocamentos[pos] + 1);
      pos++;
      int numeroAscii = Character.getNumericValue((char) caractere);

      while (contador < (numeroAscii - 1)) {
        while (ManipularBits.checarBytesOcupados(quadro[j]) != 0 && contador < (numeroAscii - 1)) {
          if (pos == 4) {
            pos = 0;
          } //fim do if

          int numero = ManipularBits.lerBits(quadro[j], deslocamentos[pos], 8);
          while (numero == 0) {
            if (pos == 4) {
              pos = 0;
            } //fim do if
            numero = ManipularBits.lerBits(quadro[j], deslocamentos[pos], 8);
            if (numero != 0) {
              break;
            } //fim do if
            pos++;
          } //fim do while

          quadroDesenquadrado[k] = ManipularBits.inserirBitsPos(quadroDesenquadrado[k], numero, 0);
          quadro[j] = ManipularBits.zerarBytes(quadro[j], (deslocamentos[pos] + 1) - 8,
              deslocamentos[pos] + 1);

          if (ManipularBits.checarBytesOcupados(quadroDesenquadrado[k]) != 4) {
            quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 8);
          } //fim do if

          if (ManipularBits.checarBytesOcupados(quadroDesenquadrado[k]) == 4) {
            k++;
          } //fim do if
          contador++;
          pos++;
        } //fim do while

        j++;
      } //fim do while
      contador = 0;
    } //fim do while

    if (ManipularBits.checarBytesOcupados(quadroDesenquadrado[quadroDesenquadrado.length - 1]) != 4
        && (ManipularBits.lerBits(quadroDesenquadrado[quadroDesenquadrado.length - 1], 7,
            8) == 0)) {
      quadroDesenquadrado[quadroDesenquadrado.length - 1] =
          ManipularBits.deslocarParaDireita(quadroDesenquadrado[quadroDesenquadrado.length - 1], 8);
    } //fim do if

    return quadroDesenquadrado;
  }//fim do metodo camadaEnlaceDadosReceptoraContagemDeCaracteres

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes
  * Funcao: Metodo que implementa o desenquadramento por insercao de bytes.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes(int quadro[]) {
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
            } //fim do if
          } else if (numero == esc) {
            if (escape == true) {
              quadroAux[j] = esc;
              j++;
              escape = false;
            } else {
              escape = true;
            } //fim do if
          } else {
            quadroAux[j] = numero;
            j++;
          } //fim do if
        } //fim do if
      } //fim do for
    } //fim do for

    quadroAux = removerElementosVazios(quadroAux);

    int[] quadroDesenquadrado = new int[(int) Math.ceil((double) quadroAux.length / 4)];

    int k = 0;

    for (int i = 0; i < quadroAux.length; i++) {
      if (ManipularBits.checarBytesOcupados(quadroDesenquadrado[k]) == 4) {
        k++;
      } //fim do if

      quadroDesenquadrado[k] =
          ManipularBits.inserirBitsPos(quadroDesenquadrado[k], quadroAux[i], 0);

      if (ManipularBits.checarBytesOcupados(quadroDesenquadrado[k]) != 4) {
        quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 8);
      } //fim do if
    } //fim do for

    if (ManipularBits.checarBytesOcupados(quadroDesenquadrado[quadroDesenquadrado.length - 1]) != 4
        && (ManipularBits.lerBits(quadroDesenquadrado[quadroDesenquadrado.length - 1], 7,
            8) == 0)) {
      quadroDesenquadrado[quadroDesenquadrado.length - 1] =
          ManipularBits.deslocarParaDireita(quadroDesenquadrado[quadroDesenquadrado.length - 1], 8);
    } //fim do if

    return quadroDesenquadrado;

  }//fim do metodo camadaEnlaceDadosReceptoraInsercaoDeBytes

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits
  * Funcao: Metodo que implementa o desenquadramento por insercao de bits.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits(int quadro[]) {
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
                if (ManipularBits.lerBit(quadro[i + 1],
                    (ManipularBits.posicaoByteEsquerdo(quadro[i + 1]) * 8) - 1) == 0) {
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
              quadroDesenquadrado[k] =
                  ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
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

      quadroDesenquadradoFinal[y] =
          ManipularBits.inserirBitsPos(quadroDesenquadradoFinal[y], quadroAux[i], 0);

      if (ManipularBits.checarBytesOcupados(quadroDesenquadradoFinal[y]) != 4) {
        quadroDesenquadradoFinal[y] =
            ManipularBits.deslocarParaEsquerda(quadroDesenquadradoFinal[y], 8);
      } //fim do if
    } //fim do for

    if (ManipularBits
        .checarBytesOcupados(quadroDesenquadradoFinal[quadroDesenquadradoFinal.length - 1]) != 4
        && (ManipularBits.lerBits(quadroDesenquadradoFinal[quadroDesenquadradoFinal.length - 1], 7,
            8) == 0)) {
      quadroDesenquadradoFinal[quadroDesenquadradoFinal.length - 1] = ManipularBits
          .deslocarParaDireita(quadroDesenquadradoFinal[quadroDesenquadradoFinal.length - 1], 8);
    } //fim do if

    return quadroDesenquadradoFinal;

  }//fim do metodo camadaEnlaceDadosReceptoraInsercaoDeBits

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica
  * Funcao: Metodo que implementa o desenquadramento por violacao da camada fisica.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica(int quadro[]) {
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
    int[] quadroErro = null;

    switch (tipoDeControleDeErro) {
      case 0: //bit de paridade par
        quadroErro = camadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n" + "Controle de Erro: Bit de Paridade (Par)" + "\n");
        }); // fim do runLater
        break;
      case 1: //bit de paridade impar
        quadroErro = camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n" + "Controle de Erro: Bit de Paridade (Impar)" + "\n");
        }); // fim do runLater
        break;
      case 2: //CRC
        quadroErro = camadaEnlaceDadosReceptoraControleDeErroCRC(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n" + "Controle de Erro: CRC" + "\n");
        }); // fim do runLater
        break;
      case 3: //codigo de hamming
        quadroErro = camadaEnlaceDadosReceptoraControleDeErroCodigoDeHamming(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n" + "Controle de Erro: Codigo de Hamming" + "\n");
        }); // fim do runLater
        break;
    }//fim do switch/case

    if (tipoDeEnquadramento != 3) {
      for (int i = 0; i < quadroErro.length; i++) {
        int num = quadroErro[i];
        int posicao = i;
        try {
          Thread.sleep(20);
        } catch (InterruptedException e) {

        } // fim do try/catch
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n" + "Quadro sem o Controle de Erro" + "["
              + posicao + "]" + ": " + ManipularBits.mostrarBits(num));
        }); // fim do runLater
      } // fim do for
    } //fim do if

    return quadroErro;
  }//fim do metodo camadaEnlaceDadosReceptoraControleDeErro

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar
  * Funcao: Metodo que implementa o controle de erro por bit de paridade par.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public static int[] camadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar(int quadro[]) {
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadroSemControleDeErro = new ArrayList<Integer>();
    int numerosParidade = 0;

    int tamanho = CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
        .get(CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size() - 1) + 1;
    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    }
    posicoes.add((tamanhoBytes * 8) - 1);

    for (int i = 0; i < quadro.length; i++) {
      for (int j = posicoes.get(i); j >= 0; j--) {
        int bitLido = ManipularBits.lerBit(quadro[i], j);
        quadros.add(bitLido);
      } // fim do for
    } // fim do for

    int x = 0;

    for (int i = 0; i < quadros.size(); i++) {
      if (x < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size()) {
        if (i <= CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x)) {
          if (i != CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x)) {
            quadroSemControleDeErro.add(quadros.get(i));
          } else {
          } //fim do if
          if (quadros.get(i) == 1) {
            numerosParidade++;
          } // fim do if

          if (i == CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x)) {
            if (numerosParidade % 2 == 0) {
            } else {
              erro = true;
            } // fim do if
            numerosParidade = 0;
            x++;
          } //fim do if
        } //fim do if
      } //fim do if
    } // fim do for

    //! funcao para transformar arraylist em int[]
    int[] quadroControleDeErro =
        new int[(int) Math.ceil((double) quadroSemControleDeErro.size() / 32)];

    int k = 31;
    int j = 0;
    for (int i = 0; i < quadroSemControleDeErro.size(); i++) {
      if (k == -1) {
        k = 31;
        j++;
      } //fim do if

      if (quadroSemControleDeErro.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      } //fim do if
      k--;
    } // fim do for

    int checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } //fim do if

    return quadroControleDeErro;

  }//fim do metodo camadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar
  * Funcao: Metodo que implementa o controle de erro por bit de paridade impar.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar(int quadro[]) {
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadroSemControleDeErro = new ArrayList<Integer>();
    int numerosParidade = 0;

    int tamanho = CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
        .get(CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size() - 1) + 1;
    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    }
    posicoes.add((tamanhoBytes * 8) - 1);

    for (int i = 0; i < quadro.length; i++) {
      for (int j = posicoes.get(i); j >= 0; j--) {
        int bitLido = ManipularBits.lerBit(quadro[i], j);
        quadros.add(bitLido);
      } // fim do for
    } // fim do for

    if (quadros.size() % 8 != 0) {
    } //fim do if

    int x = 0;

    for (int i = 0; i < quadros.size(); i++) {
      if (x < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size()) {
        if (i <= CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x)) {
          if (i != CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x)) {
            quadroSemControleDeErro.add(quadros.get(i));
          } else {
          } //fim do if
          if (quadros.get(i) == 1) {
            numerosParidade++;
          } // fim do if

          if (i == CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x)) {
            if (numerosParidade % 2 == 0) {
              erro = true;
            } else {
            } // fim do if
            numerosParidade = 0;
            x++;
          } //fim do if
        } //fim do if
      } //fim do if
    } // fim do for

    //! funcao para transformar arraylist em int[]
    int[] quadroControleDeErro =
        new int[(int) Math.ceil((double) quadroSemControleDeErro.size() / 32)];

    int k = 31;
    int j = 0;
    for (int i = 0; i < quadroSemControleDeErro.size(); i++) {
      if (k == -1) {
        k = 31;
        j++;
      } //fim do if

      if (quadroSemControleDeErro.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      } //fim do if
      k--;
    } // fim do for

    int checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } //fim do if

    return quadroControleDeErro;
  }//fim do metodo camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErroCRC
  * Funcao: Metodo que implementa o controle de erro por CRC.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosReceptoraControleDeErroCRC(int quadro[]) {
    String Polinomio = "100000100110000010001110110110111";
    StringBuilder quadroString = new StringBuilder();

    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadroSemControleDeErro = new ArrayList<Integer>();

    int tamanho = CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
        .get(CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size() - 1);
    int inteiros = tamanho / 32;
    int resto1 = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto1 / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } //fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

    for (int i = 0; i < quadro.length; i++) {
      for (int j = posicoes.get(i); j >= 0; j--) {
        int bitLido = ManipularBits.lerBit(quadro[i], j);
        quadros.add(bitLido);
      } // fim do for
    } // fim do for

    int x = 0;

    for (int i = 0; i < quadros.size(); i++) {
      if (x < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size()) {
        if (i <= CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x)) {
          if (i < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x) - 32) {
            quadroSemControleDeErro.add(quadros.get(i));
          } //fim do if

          if (i != CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x)) { // ESSE IF SEPA NEM FUNCIONA / precisa
            quadroString.append(quadros.get(i));
          } //fim do if

          if (i == CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x) - 1) {
            //REALIZAR CALCULO PARA VER SE O RESTO TAH CERTO
            String resto = encontrarResto(Polinomio, quadroString.toString());

            for (int l = 0; l < resto.length(); l++) {
              // Verifica se o caractere atual e diferente de '0'
              if (resto.charAt(l) != '0') {
                erro = true;
                break; // Se encontrar um caractere diferente de '0', interrompe o loop
              } //fim do if
            } //fim do for

            // Se nao encontrou nenhum caractere diferente de '0', imprime "TUDO CERTO NAO TEM ERRO"
            if (!erro) {
            } //fim do if
            quadroString = new StringBuilder();
            x++;
          } //fim do if
        } //fim do if
      } //fim do if
    } // fim do for

    //! funcao para transformar arraylist em int[]
    int[] quadroControleDeErro =
        new int[(int) Math.ceil((double) quadroSemControleDeErro.size() / 32)];

    int k = 31;
    int j = 0;
    for (int i = 0; i < quadroSemControleDeErro.size(); i++) {
      if (k == -1) {
        k = 31;
        j++;
      } //fim do if

      if (quadroSemControleDeErro.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      } //fim do if
      k--;
    } // fim do for

    int checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } //fim do if

    return quadroControleDeErro;
  }//fim do metodo camadaEnlaceDadosReceptoraControleDeErroCRC

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErroCodigoDeHamming
  * Funcao: Metodo que implementa o controle de erro da camada de enlace de dados receptora.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public static int[] camadaEnlaceDadosReceptoraControleDeErroCodigoDeHamming(int quadro[]) {
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadroSemControleDeErro = new ArrayList<Integer>();
    ArrayList<Integer> quadroHamming = new ArrayList<Integer>();

    int tamanho = CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
        .get(CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size() - 1) + 1;
    int inteiros = tamanho / 32;
    int resto1 = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto1 / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } //fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

    for (int i = 0; i < quadro.length; i++) {
      for (int j = posicoes.get(i); j >= 0; j--) {
        int bitLido = ManipularBits.lerBit(quadro[i], j);
        quadros.add(bitLido);
      } // fim do for
    } // fim do for

    int x = 0;

    int posicao = 1;

    for (int i = 0; i < quadros.size(); i++) {
      if (x < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size()) {
        if (i <= CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x)) {
          if (i < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x)
              && !((posicao & (posicao - 1)) == 0 && posicao != 0)) {
            quadroSemControleDeErro.add(quadros.get(i));
          } //fim do if

          posicao++;

          if (i != CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x)) { // ESSE IF SEPA NEM FUNCIONA / precisa
            quadroHamming.add(quadros.get(i));
          } //fim do if

          if (i == CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x) - 1) {
            //REALIZAR CALCULO PARA VER SE O RESTO TAH CERTO

            ArrayList<ArrayList<Integer>> resultadoK = calcularPotencias(quadroHamming);
            ArrayList<ArrayList<Integer>> posicoesParidade = criarArrayListDePosicoes(resultadoK);

            verificarBitParidade(posicoesParidade, quadroHamming);
            quadroHamming = new ArrayList<Integer>();
            posicao = 1;
            x++;
          } //fim do if
        } //fim do if
      } //fim do if
    } // fim do for

    //! funcao para transformar arraylist em int[]
    int[] quadroControleDeErro =
        new int[(int) Math.ceil((double) quadroSemControleDeErro.size() / 32)];

    int k = 31;
    int j = 0;
    for (int i = 0; i < quadroSemControleDeErro.size(); i++) {
      if (k == -1) {
        k = 31;
        j++;
      } //fim do if

      if (quadroSemControleDeErro.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      } //fim do if
      k--;
    } // fim do for

    int checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } //fim do if

    return quadroControleDeErro;
  }//fim do metodo camadaEnlaceDadosReceptoraControleDeErroCodigoDeHamming

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeFluxo
  * Funcao: Metodo que implementa o controle de fluxo da camada de enlace de dados receptora.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public void camadaEnlaceDadosReceptoraControleDeFluxo(int quadro[]) {
    switch (CamadaEnlaceDadosHost1.tipoDeJanelaDeslizante) {
      case 0: //protocolo de janela deslizante de 1 bit
        camadaEnlaceDadosReceptoraJanelaDeslizanteUmBit(quadro);
        break;
      case 1: //protocolo de janela deslizante go-back-n
        camadaEnlaceDadosReceptoraJanelaDeslizanteGoBackN(quadro);
        break;
      case 2: //protocolo de janela deslizante com retransmissão seletiva
        camadaEnlaceDadosReceptoraJanelaDeslizanteComRetransmissaoSeletiva(quadro);
        //codigo
        break;
    }//fim do switch/case
  }//fim do metodo camadaEnlaceDadosReceptoraControleDeFluxo

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraJanelaComRetransmissaoSeletiva
  * Funcao: Metodo que implementa o protocolo de janela deslizante com retransmissao seletiva.
  * Parametros: int quadro[]
  * Retorno: void
  *************************************************************** */
  private void camadaEnlaceDadosReceptoraJanelaDeslizanteComRetransmissaoSeletiva(int[] quadro) {
    ArrayList<Integer> quadros = new ArrayList<Integer>();

    int tamanho = CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo
        .get(CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo.size() - 1);
    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    MeioDeComunicacao.controleDoMeio.release();

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } //fim do for
    posicoes.add((tamanhoBytes * 8) - 1);



    for (int i = 0; i < quadro.length; i++) {
      for (int j = posicoes.get(i); j >= 0; j--) {
        int bitLido = ManipularBits.lerBit(quadro[i], j);
        quadros.add(bitLido);
      } // fim do for
    } // fim do for

    while (quadros.size() != tamanho) {
      quadros.remove(quadros.size() - 1);
    } //fim do while



    ArrayList<Integer> seqNumBinario = new ArrayList<Integer>();
    for (int i = 0; i < CamadaEnlaceDadosHost1.tamanhoDaSequencia; i++) {
      seqNumBinario.add(quadros.get(quadros.size() - 1));
      quadros.remove(quadros.size() - 1);
    } //fim do for
    Collections.reverse(seqNumBinario);
    int seqNum = arrayListDeBitsParaInt(seqNumBinario);



    //! funcao para transformar arraylist em int[]
    int[] quadroParaVerErro = new int[(int) Math.ceil((double) quadros.size() / 32)];

    int k = 31;
    int j = 0;
    for (int i = 0; i < quadros.size(); i++) {
      if (k == -1) {
        k = 31;
        j++;
      } //fim do if

      if (quadros.get(i) == 1) {
        quadroParaVerErro[j] = ManipularBits.adicionarBit1(quadroParaVerErro[j], k);
      } else {
        quadroParaVerErro[j] = ManipularBits.adicionarBit0(quadroParaVerErro[j], k);
      } //fim do if
      k--;
    } // fim do for

    tamanho = quadros.size();
    inteiros = tamanho / 32;
    resto = tamanho - (inteiros * 32);
    tamanhoBytes = (int) Math.ceil((double) resto / 8);

    posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    }
    posicoes.add((tamanhoBytes * 8) - 1);


    int checar = (posicoes.get(quadroParaVerErro.length - 1) + 1) / 8;
    if (checar != 4 && k >= 7) {
      quadroParaVerErro[quadroParaVerErro.length - 1] = ManipularBits
          .deslocarParaDireita(quadroParaVerErro[quadroParaVerErro.length - 1], 32 - checar * 8);
    } //fim do if

    boolean erroQuadro = camadaEnlaceDadosReceptoraControleDeErroQuadroUnico(quadroParaVerErro);


    if (JanelaDeslizanteRetransmissaoSeletiva.numeroDeSequenciaEstaNaJanela(seqNum)
        && !pacotesRecebidos.containsKey(seqNum)) {

      if (erroQuadro) {
        if (AnimacaoFluxoDeBits.ocorreuErro == true) {
          ocorreuErroGeral = true;

          Platform.runLater(() -> {
            Principal.areaDeTextoHost2
                .appendText("\n" + "O quadro recebido possui erro e nao foi detectado.");
          }); // fim do runLater
        } else {
          Platform.runLater(() -> {
            Principal.areaDeTextoHost2.appendText("\n" + "O quadro recebido nao possui erro.");
          }); // fim do runLater
        } //fim do if


        pacotesRecebidos.put(seqNum, quadros);
        JanelaDeslizanteRetransmissaoSeletiva.receberPacote(seqNum);


        seqNumBinario.add(0);

        //! funcao para transformar arraylist em int[]
        int[] ack = new int[(int) Math.ceil((double) seqNumBinario.size() / 32)];

        k = 31;
        j = 0;
        for (int i = 0; i < seqNumBinario.size(); i++) {
          if (k == -1) {
            k = 31;
            j++;
          } //fim do if

          if (seqNumBinario.get(i) == 1) {
            ack[j] = ManipularBits.adicionarBit1(ack[j], k);
          } else {
            ack[j] = ManipularBits.adicionarBit0(ack[j], k);
          } //fim do if
          k--;
        } // fim do for

        tamanho = seqNumBinario.size();
        inteiros = tamanho / 32;
        resto = tamanho - (inteiros * 32);
        tamanhoBytes = (int) Math.ceil((double) resto / 8);

        posicoes = new ArrayList<Integer>();
        for (int i = 0; i < inteiros; i++) {
          posicoes.add(31);
        } //fim do for
        posicoes.add((tamanhoBytes * 8) - 1);

        checar = (posicoes.get(ack.length - 1) + 1) / 8;
        if (checar != 4 && k >= 7) {
          ack[ack.length - 1] =
              ManipularBits.deslocarParaDireita(ack[ack.length - 1], 32 - checar * 8);
        } //fim do if

        try {
          Thread.sleep(10000);
        } catch (InterruptedException e) {


        } // fim do try/catch

        MeioDeComunicacao.controleDoMeio.acquireUninterruptibly();
        CamadaEnlaceDadosHost1.ackChecando = true;

        int[] ackComControle = camadaEnlaceDadosTransmissoraControleDeErro(ack,
            CamadaEnlaceDadosHost1.tamanhoDaSequencia + 1);


        CamadaFisicaHost2.camadaFisicaTransmissoraAck(ackComControle);



      } else {
        CamadaEnlaceDadosHost1.ackChecando = true;
        if (!JanelaDeslizanteRetransmissaoSeletiva.nacksEnviados.contains(seqNum)) {
          JanelaDeslizanteRetransmissaoSeletiva.nacksEnviados.add(seqNum);

          seqNumBinario.add(1);
          //! funcao para transformar arraylist em int[]
          int[] ack = new int[(int) Math.ceil((double) seqNumBinario.size() / 32)];

          k = 31;
          j = 0;
          for (int i = 0; i < seqNumBinario.size(); i++) {
            if (k == -1) {
              k = 31;
              j++;
            } //fim do if

            if (seqNumBinario.get(i) == 1) {
              ack[j] = ManipularBits.adicionarBit1(ack[j], k);
            } else {
              ack[j] = ManipularBits.adicionarBit0(ack[j], k);
            } //fim do if
            k--;
          } // fim do for

          tamanho = seqNumBinario.size();
          inteiros = tamanho / 32;
          resto = tamanho - (inteiros * 32);
          tamanhoBytes = (int) Math.ceil((double) resto / 8);

          posicoes = new ArrayList<Integer>();
          for (int i = 0; i < inteiros; i++) {
            posicoes.add(31);
          } //fim do for
          posicoes.add((tamanhoBytes * 8) - 1);

          checar = (posicoes.get(ack.length - 1) + 1) / 8;
          if (checar != 4 && k >= 7) {
            ack[ack.length - 1] =
                ManipularBits.deslocarParaDireita(ack[ack.length - 1], 32 - checar * 8);
          } //fim do if

          try {
            Thread.sleep(10000);
          } catch (InterruptedException e) {


          } // fim do try/catch

          MeioDeComunicacao.controleDoMeio.acquireUninterruptibly();
          CamadaEnlaceDadosHost1.ackChecando = true;

          int[] ackComControle = camadaEnlaceDadosTransmissoraControleDeErro(ack,
              CamadaEnlaceDadosHost1.tamanhoDaSequencia + 1);


          CamadaFisicaHost2.camadaFisicaTransmissoraAck(ackComControle);

        } //fim do if


        if (AnimacaoFluxoDeBits.ocorreuErro == true) {

          Platform.runLater(() -> {
            Principal.areaDeTextoHost2
                .appendText("\n" + "O quadro recebido possui erro e foi detectado.");
          }); // fim do runLater
        } //fim do if
      } //fim do if
    } else {


      if (erroQuadro) {
        if (pacotesRecebidos.containsKey(seqNum)) {
          if (AnimacaoFluxoDeBits.ocorreuErro == true) {

          } //fim do if



          seqNumBinario.add(0);
          //! funcao para transformar arraylist em int[]
          int[] ack = new int[(int) Math.ceil((double) seqNumBinario.size() / 32)];

          k = 31;
          j = 0;
          for (int i = 0; i < seqNumBinario.size(); i++) {
            if (k == -1) {
              k = 31;
              j++;
            } //fim do if

            if (seqNumBinario.get(i) == 1) {
              ack[j] = ManipularBits.adicionarBit1(ack[j], k);
            } else {
              ack[j] = ManipularBits.adicionarBit0(ack[j], k);
            } //fim do if
            k--;
          } // fim do for

          tamanho = seqNumBinario.size();
          inteiros = tamanho / 32;
          resto = tamanho - (inteiros * 32);
          tamanhoBytes = (int) Math.ceil((double) resto / 8);

          posicoes = new ArrayList<Integer>();
          for (int i = 0; i < inteiros; i++) {
            posicoes.add(31);
          } //fim do for
          posicoes.add((tamanhoBytes * 8) - 1);

          checar = (posicoes.get(ack.length - 1) + 1) / 8;
          if (checar != 4 && k >= 7) {
            ack[ack.length - 1] =
                ManipularBits.deslocarParaDireita(ack[ack.length - 1], 32 - checar * 8);
          } //fim do if

          try {
            Thread.sleep(10000);
          } catch (InterruptedException e) {


          } // fim do try/catch

          MeioDeComunicacao.controleDoMeio.acquireUninterruptibly();
          CamadaEnlaceDadosHost1.ackChecando = true;

          int[] ackComControle = camadaEnlaceDadosTransmissoraControleDeErro(ack,
              CamadaEnlaceDadosHost1.tamanhoDaSequencia + 1);

          CamadaFisicaHost2.camadaFisicaTransmissoraAck(ackComControle);
        } //fim do if
      } else {
        CamadaEnlaceDadosHost1.ackChecando = true;
      } //fim do if
    } //fim do if

    if (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size() == pacotesRecebidos.size()) {
      try {
        fim.acquire();
      } catch (InterruptedException e) {

      }

      List<Map.Entry<Integer, ArrayList<Integer>>> entryList =
          new ArrayList<>(pacotesRecebidos.entrySet());
      Collections.sort(entryList, Comparator.comparing(Map.Entry::getKey));
      ArrayList<Integer> result = new ArrayList<>();
      // Iterar sobre a lista ordenada e adicionar os valores ao ArrayList resultante
      for (Map.Entry<Integer, ArrayList<Integer>> entry : entryList) {
        result.addAll(entry.getValue());
      } // fim do for


      //! funcao para transformar arraylist em int[]
      int[] quadroResultadoFluxo = new int[(int) Math.ceil((double) result.size() / 32)];

      k = 31;
      j = 0;
      for (int i = 0; i < result.size(); i++) {
        if (k == -1) {
          k = 31;
          j++;
        } //fim do if

        if (result.get(i) == 1) {
          quadroResultadoFluxo[j] = ManipularBits.adicionarBit1(quadroResultadoFluxo[j], k);
        } else {
          quadroResultadoFluxo[j] = ManipularBits.adicionarBit0(quadroResultadoFluxo[j], k);
        } //fim do if
        k--;
      } // fim do for

      tamanho = result.size();
      inteiros = tamanho / 32;
      resto = tamanho - (inteiros * 32);
      tamanhoBytes = (int) Math.ceil((double) resto / 8);

      posicoes = new ArrayList<Integer>();
      for (int i = 0; i < inteiros; i++) {
        posicoes.add(31);
      } //fim do for
      posicoes.add((tamanhoBytes * 8) - 1);

      checar = (posicoes.get(quadroResultadoFluxo.length - 1) + 1) / 8;
      if (checar != 4 && k >= 7) {
        quadroResultadoFluxo[quadroResultadoFluxo.length - 1] = ManipularBits.deslocarParaDireita(
            quadroResultadoFluxo[quadroResultadoFluxo.length - 1], 32 - checar * 8);
      } //fim do if


      int[] quadroEnquadramento = quadro;

      StringBuilder sb = new StringBuilder();
      sb.append("┏┓        ┓    ┓   ┏┓  ┓      ┳┓\n");
      sb.append("┃ ┏┓┏┳┓┏┓┏┫┏┓ ┏┫┏┓ ┣ ┏┓┃┏┓┏┏┓ ┣┫┏┓┏┏┓┏┓╋┏┓┏┓┏┓\n");
      sb.append("┗┛┗┻┛┗┗┗┻┗┻┗┻ ┗┻┗  ┗┛┛┗┗┗┻┗┗  ┛┗┗ ┗┗ ┣┛┗┗┛┛ ┗┻\n");

      Platform.runLater(() -> {
        Principal.areaDeTextoHost2.appendText("\n\n" + sb.toString());
      }); // fim do runLater

      int[] quadroControleDeErro = camadaEnlaceDadosReceptoraControleDeErro(quadroResultadoFluxo);
      if (erro == true) {
        Principal.areaDeTextoHost2.appendText("\n" + "Erro na transmissao" + "\n");
      } else if (erro == false && ocorreuErroGeral == true) {
        Principal.areaDeTextoHost2
            .appendText("\n" + "Erro nao detectado pelo controle de erro" + "\n");
      } //fim do if
      if (erro == true) {
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n" + "Erro na transmissao" + "\n");
          StackPane pane = new StackPane();
          Image detectado = new Image("/img/detectado.png");
          ImageView imageView = new ImageView(detectado);
          imageView.setPreserveRatio(true);
          imageView.setFitWidth(800);
          Image voltar = new Image("/img/voltar.png");
          ImageView imageViewVoltar = new ImageView(voltar);
          imageViewVoltar.setPreserveRatio(true);
          imageViewVoltar.setFitWidth(150);
          imageViewVoltar.setTranslateX(-270);
          imageViewVoltar.setTranslateY(100);
          imageViewVoltar.setCursor(Cursor.HAND);
          imageViewVoltar.setOnMouseClicked(e -> {
            Principal.raiz.getChildren().remove(pane);
            Principal.entradaDeTexto.setDisable(false);
          });
          pane.getChildren().add(imageView);
          pane.getChildren().add(imageViewVoltar);
          pane.layoutXProperty()
              .bind(Principal.raiz.widthProperty().subtract(pane.widthProperty()).divide(2));
          pane.layoutYProperty()
              .bind(Principal.raiz.heightProperty().subtract(pane.heightProperty()).divide(2));
          Principal.raiz.getChildren().add(pane);
        }); // fim do runLater
      } else if (erro == false && ocorreuErroGeral == true) {
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n" + "Erro nao detectado pelo controle de erro" + "\n");

          StackPane pane = new StackPane();
          Image naodetectado = new Image("/img/naodetectado.png");
          ImageView imageView = new ImageView(naodetectado);
          imageView.setPreserveRatio(true);
          imageView.setFitWidth(800);
          Image voltar = new Image("/img/voltar.png");
          ImageView imageViewVoltar = new ImageView(voltar);
          imageViewVoltar.setPreserveRatio(true);
          imageViewVoltar.setFitWidth(150);
          imageViewVoltar.setTranslateX(-270);
          imageViewVoltar.setTranslateY(100);
          imageViewVoltar.setCursor(Cursor.HAND);
          imageViewVoltar.setOnMouseClicked(e -> {
            Principal.raiz.getChildren().remove(pane);
            Principal.entradaDeTexto.setDisable(false);
          }); // fim do setOnMouseClicked
          pane.getChildren().add(imageView);
          pane.getChildren().add(imageViewVoltar);
          pane.layoutXProperty()
              .bind(Principal.raiz.widthProperty().subtract(pane.widthProperty()).divide(2));
          pane.layoutYProperty()
              .bind(Principal.raiz.heightProperty().subtract(pane.heightProperty()).divide(2));
          Principal.raiz.getChildren().add(pane);
        }); // fim do runLater
      } else {
        quadroEnquadramento = camadaEnlaceDadosReceptoraEnquadramento(quadroControleDeErro);
      } //fim do if
      if (ocorreuErroGeral == false) {
        cdar = new CamadaDeAplicacaoHost2();
        cdar.camadaDeAplicacaoReceptora(quadroEnquadramento);
      } //fim do if
    } //fim do if

  } //fim do metodo camadaEnlaceDadosReceptoraJanelaDeslizanteComRetransmissaoSeletiva

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraJanelaDeslizanteGoBackN
  * Funcao: Metodo que implementa o protocolo de janela deslizante go-back-n.
  * Parametros: int quadro[]
  * Retorno: void
  *************************************************************** */
  private void camadaEnlaceDadosReceptoraJanelaDeslizanteGoBackN(int[] quadro) {
    ArrayList<Integer> quadros = new ArrayList<Integer>();

    int tamanho = CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo
        .get(CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo.size() - 1);
    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    MeioDeComunicacao.controleDoMeio.release();

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } //fim do for
    posicoes.add((tamanhoBytes * 8) - 1);



    for (int i = 0; i < quadro.length; i++) {
      for (int j = posicoes.get(i); j >= 0; j--) {
        int bitLido = ManipularBits.lerBit(quadro[i], j);
        quadros.add(bitLido);
      } // fim do for
    } // fim do for

    while (quadros.size() != tamanho) {
      quadros.remove(quadros.size() - 1);
    } //fim do while



    ArrayList<Integer> seqNumBinario = new ArrayList<Integer>();
    for (int i = 0; i < CamadaEnlaceDadosHost1.tamanhoDaSequencia; i++) {
      seqNumBinario.add(quadros.get(quadros.size() - 1));
      quadros.remove(quadros.size() - 1);
    } //fim do for
    Collections.reverse(seqNumBinario);
    int seqNum = arrayListDeBitsParaInt(seqNumBinario);



    //! funcao para transformar arraylist em int[]
    int[] quadroParaVerErro = new int[(int) Math.ceil((double) quadros.size() / 32)];

    int k = 31;
    int j = 0;
    for (int i = 0; i < quadros.size(); i++) {
      if (k == -1) {
        k = 31;
        j++;
      } //fim do if

      if (quadros.get(i) == 1) {
        quadroParaVerErro[j] = ManipularBits.adicionarBit1(quadroParaVerErro[j], k);
      } else {
        quadroParaVerErro[j] = ManipularBits.adicionarBit0(quadroParaVerErro[j], k);
      } //fim do if
      k--;
    } // fim do for

    tamanho = quadros.size();
    inteiros = tamanho / 32;
    resto = tamanho - (inteiros * 32);
    tamanhoBytes = (int) Math.ceil((double) resto / 8);

    posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    }
    posicoes.add((tamanhoBytes * 8) - 1);

    int checar = (posicoes.get(quadroParaVerErro.length - 1) + 1) / 8;
    if (checar != 4 && k >= 7) {
      quadroParaVerErro[quadroParaVerErro.length - 1] = ManipularBits
          .deslocarParaDireita(quadroParaVerErro[quadroParaVerErro.length - 1], 32 - checar * 8);
    } //fim do if

    boolean erroQuadro = camadaEnlaceDadosReceptoraControleDeErroQuadroUnico(quadroParaVerErro);



    if (JanelaDeslizanteGoBackN.numeroDeSequenciaEstaNaJanela(seqNum)
        && !pacotesRecebidos.containsKey(seqNum)) {

      if (erroQuadro) {
        if (AnimacaoFluxoDeBits.ocorreuErro == true) {
          ocorreuErroGeral = true;

          Platform.runLater(() -> {
            Principal.areaDeTextoHost2
                .appendText("\n" + "O quadro recebido possui erro e nao foi detectado.");
          }); // fim do runLater
        } else {
          Platform.runLater(() -> {
            Principal.areaDeTextoHost2.appendText("\n" + "O quadro recebido nao possui erro.");
          }); // fim do runLater
        } //fim do if


        pacotesRecebidos.put(seqNum, quadros);
        JanelaDeslizanteGoBackN.receberPacote(seqNum);



        //! funcao para transformar arraylist em int[]
        int[] ack = new int[(int) Math.ceil((double) seqNumBinario.size() / 32)];

        k = 31;
        j = 0;
        for (int i = 0; i < seqNumBinario.size(); i++) {
          if (k == -1) {
            k = 31;
            j++;
          } //fim do if

          if (seqNumBinario.get(i) == 1) {
            ack[j] = ManipularBits.adicionarBit1(ack[j], k);
          } else {
            ack[j] = ManipularBits.adicionarBit0(ack[j], k);
          } //fim do if
          k--;
        } // fim do for

        tamanho = seqNumBinario.size();
        inteiros = tamanho / 32;
        resto = tamanho - (inteiros * 32);
        tamanhoBytes = (int) Math.ceil((double) resto / 8);

        posicoes = new ArrayList<Integer>();
        for (int i = 0; i < inteiros; i++) {
          posicoes.add(31);
        } //fim do for
        posicoes.add((tamanhoBytes * 8) - 1);

        checar = (posicoes.get(ack.length - 1) + 1) / 8;
        if (checar != 4 && k >= 7) {
          ack[ack.length - 1] =
              ManipularBits.deslocarParaDireita(ack[ack.length - 1], 32 - checar * 8);
        } //fim do if

        try {
          Thread.sleep(10000);
        } catch (InterruptedException e) {


        } // fim do try/catch

        MeioDeComunicacao.controleDoMeio.acquireUninterruptibly();
        CamadaEnlaceDadosHost1.ackChecando = true;

        int[] ackComControle = camadaEnlaceDadosTransmissoraControleDeErro(ack,
            CamadaEnlaceDadosHost1.tamanhoDaSequencia);


        CamadaFisicaHost2.camadaFisicaTransmissoraAck(ackComControle);



      } else {
        CamadaEnlaceDadosHost1.ackChecando = true;

        if (AnimacaoFluxoDeBits.ocorreuErro == true) {

          Platform.runLater(() -> {
            Principal.areaDeTextoHost2
                .appendText("\n" + "O quadro recebido possui erro e foi detectado.");
          }); // fim do runLater
        } //fim do if
      } //fim do if
    } else {

      if (erroQuadro) {
        if (pacotesRecebidos.containsKey(seqNum)) {

          //! funcao para transformar arraylist em int[]
          int[] ack = new int[(int) Math.ceil((double) seqNumBinario.size() / 32)];

          k = 31;
          j = 0;
          for (int i = 0; i < seqNumBinario.size(); i++) {
            if (k == -1) {
              k = 31;
              j++;
            } //fim do if

            if (seqNumBinario.get(i) == 1) {
              ack[j] = ManipularBits.adicionarBit1(ack[j], k);
            } else {
              ack[j] = ManipularBits.adicionarBit0(ack[j], k);
            } //fim do if
            k--;
          } // fim do for

          tamanho = seqNumBinario.size();
          inteiros = tamanho / 32;
          resto = tamanho - (inteiros * 32);
          tamanhoBytes = (int) Math.ceil((double) resto / 8);

          posicoes = new ArrayList<Integer>();
          for (int i = 0; i < inteiros; i++) {
            posicoes.add(31);
          } //fim do for
          posicoes.add((tamanhoBytes * 8) - 1);

          checar = (posicoes.get(ack.length - 1) + 1) / 8;
          if (checar != 4 && k >= 7) {
            ack[ack.length - 1] =
                ManipularBits.deslocarParaDireita(ack[ack.length - 1], 32 - checar * 8);
          } //fim do if

          try {
            Thread.sleep(10000);
          } catch (InterruptedException e) {


          } // fim do try/catch

          MeioDeComunicacao.controleDoMeio.acquireUninterruptibly();
          CamadaEnlaceDadosHost1.ackChecando = true;

          int[] ackComControle = camadaEnlaceDadosTransmissoraControleDeErro(ack,
              CamadaEnlaceDadosHost1.tamanhoDaSequencia);


          CamadaFisicaHost2.camadaFisicaTransmissoraAck(ackComControle);

        } //fim do if
      } else {
        CamadaEnlaceDadosHost1.ackChecando = true;

      } //fim do if
    } //fim do if



    if (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size() == pacotesRecebidos.size()) {
      try {
        fim.acquire();
      } catch (InterruptedException e) {

      } // fim do try/catch

      List<Map.Entry<Integer, ArrayList<Integer>>> entryList =
          new ArrayList<>(pacotesRecebidos.entrySet());
      Collections.sort(entryList, Comparator.comparing(Map.Entry::getKey));
      ArrayList<Integer> result = new ArrayList<>();
      // Iterar sobre a lista ordenada e adicionar os valores ao ArrayList resultante
      for (Map.Entry<Integer, ArrayList<Integer>> entry : entryList) {
        result.addAll(entry.getValue());
      } // fim do for


      //! funcao para transformar arraylist em int[]
      int[] quadroResultadoFluxo = new int[(int) Math.ceil((double) result.size() / 32)];

      k = 31;
      j = 0;
      for (int i = 0; i < result.size(); i++) {
        if (k == -1) {
          k = 31;
          j++;
        } //fim do if

        if (result.get(i) == 1) {
          quadroResultadoFluxo[j] = ManipularBits.adicionarBit1(quadroResultadoFluxo[j], k);
        } else {
          quadroResultadoFluxo[j] = ManipularBits.adicionarBit0(quadroResultadoFluxo[j], k);
        } //fim do if
        k--;
      } // fim do for

      tamanho = result.size();
      inteiros = tamanho / 32;
      resto = tamanho - (inteiros * 32);
      tamanhoBytes = (int) Math.ceil((double) resto / 8);

      posicoes = new ArrayList<Integer>();
      for (int i = 0; i < inteiros; i++) {
        posicoes.add(31);
      } //fim do for
      posicoes.add((tamanhoBytes * 8) - 1);

      checar = (posicoes.get(quadroResultadoFluxo.length - 1) + 1) / 8;
      if (checar != 4 && k >= 7) {
        quadroResultadoFluxo[quadroResultadoFluxo.length - 1] = ManipularBits.deslocarParaDireita(
            quadroResultadoFluxo[quadroResultadoFluxo.length - 1], 32 - checar * 8);
      } //fim do if

      int[] quadroEnquadramento = quadro;

      StringBuilder sb = new StringBuilder();
      sb.append("┏┓        ┓    ┓   ┏┓  ┓      ┳┓\n");
      sb.append("┃ ┏┓┏┳┓┏┓┏┫┏┓ ┏┫┏┓ ┣ ┏┓┃┏┓┏┏┓ ┣┫┏┓┏┏┓┏┓╋┏┓┏┓┏┓\n");
      sb.append("┗┛┗┻┛┗┗┗┻┗┻┗┻ ┗┻┗  ┗┛┛┗┗┗┻┗┗  ┛┗┗ ┗┗ ┣┛┗┗┛┛ ┗┻\n");

      Platform.runLater(() -> {
        Principal.areaDeTextoHost2.appendText("\n\n" + sb.toString());
      }); // fim do runLater

      int[] quadroControleDeErro = camadaEnlaceDadosReceptoraControleDeErro(quadroResultadoFluxo);
      if (erro == true) {
        Principal.areaDeTextoHost2.appendText("\n" + "Erro na transmissao" + "\n");
      } else if (erro == false && ocorreuErroGeral == true) {
        Principal.areaDeTextoHost2
            .appendText("\n" + "Erro nao detectado pelo controle de erro" + "\n");
      } //fim do if
      if (erro == true) {
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n" + "Erro na transmissao" + "\n");
          StackPane pane = new StackPane();
          Image detectado = new Image("/img/detectado.png");
          ImageView imageView = new ImageView(detectado);
          imageView.setPreserveRatio(true);
          imageView.setFitWidth(800);
          Image voltar = new Image("/img/voltar.png");
          ImageView imageViewVoltar = new ImageView(voltar);
          imageViewVoltar.setPreserveRatio(true);
          imageViewVoltar.setFitWidth(150);
          imageViewVoltar.setTranslateX(-270);
          imageViewVoltar.setTranslateY(100);
          imageViewVoltar.setCursor(Cursor.HAND);
          imageViewVoltar.setOnMouseClicked(e -> {
            Principal.raiz.getChildren().remove(pane);
            Principal.entradaDeTexto.setDisable(false);
          });
          pane.getChildren().add(imageView);
          pane.getChildren().add(imageViewVoltar);
          pane.layoutXProperty()
              .bind(Principal.raiz.widthProperty().subtract(pane.widthProperty()).divide(2));
          pane.layoutYProperty()
              .bind(Principal.raiz.heightProperty().subtract(pane.heightProperty()).divide(2));
          Principal.raiz.getChildren().add(pane);
        }); // fim do runLater
      } else if (erro == false && ocorreuErroGeral == true) {
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n" + "Erro nao detectado pelo controle de erro" + "\n");

          StackPane pane = new StackPane();
          Image naodetectado = new Image("/img/naodetectado.png");
          ImageView imageView = new ImageView(naodetectado);
          imageView.setPreserveRatio(true);
          imageView.setFitWidth(800);
          Image voltar = new Image("/img/voltar.png");
          ImageView imageViewVoltar = new ImageView(voltar);
          imageViewVoltar.setPreserveRatio(true);
          imageViewVoltar.setFitWidth(150);
          imageViewVoltar.setTranslateX(-270);
          imageViewVoltar.setTranslateY(100);
          imageViewVoltar.setCursor(Cursor.HAND);
          imageViewVoltar.setOnMouseClicked(e -> {
            Principal.raiz.getChildren().remove(pane);
            Principal.entradaDeTexto.setDisable(false);
          });
          pane.getChildren().add(imageView);
          pane.getChildren().add(imageViewVoltar);
          pane.layoutXProperty()
              .bind(Principal.raiz.widthProperty().subtract(pane.widthProperty()).divide(2));
          pane.layoutYProperty()
              .bind(Principal.raiz.heightProperty().subtract(pane.heightProperty()).divide(2));
          Principal.raiz.getChildren().add(pane);
        }); // fim do runLater
      } else {
        quadroEnquadramento = camadaEnlaceDadosReceptoraEnquadramento(quadroControleDeErro);
      } //fim do if
      if (ocorreuErroGeral == false) {
        cdar = new CamadaDeAplicacaoHost2();
        cdar.camadaDeAplicacaoReceptora(quadroEnquadramento);
      } //fim do if
    } //fim do if
  } //fim do metodo camadaEnlaceDadosReceptoraJanelaDeslizanteGoBackN 

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraJanelaDeslizanteUmBit
  * Funcao: Metodo que implementa o protocolo de janela deslizante de um bit.
  * Parametros: int quadro[]
  * Retorno: void
  *************************************************************** */
  private void camadaEnlaceDadosReceptoraJanelaDeslizanteUmBit(int[] quadro) {
    ArrayList<Integer> quadros = new ArrayList<Integer>();

    int tamanho = CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo
        .get(CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo.size() - 1);
    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } //fim do for
    posicoes.add((tamanhoBytes * 8) - 1);



    for (int i = 0; i < quadro.length; i++) {
      for (int j = posicoes.get(i); j >= 0; j--) {
        int bitLido = ManipularBits.lerBit(quadro[i], j);
        quadros.add(bitLido);
      } // fim do for
    } // fim do for

    while (quadros.size() != tamanho) {
      quadros.remove(quadros.size() - 1);
    } //fim do while



    int seqNum = quadros.get(quadros.size() - 1);
    quadros.remove(quadros.size() - 1);

    //! funcao para transformar arraylist em int[]
    int[] quadroParaVerErro = new int[(int) Math.ceil((double) quadros.size() / 32)];

    int k = 31;
    int j = 0;
    for (int i = 0; i < quadros.size(); i++) {
      if (k == -1) {
        k = 31;
        j++;
      } //fim do if

      if (quadros.get(i) == 1) {
        quadroParaVerErro[j] = ManipularBits.adicionarBit1(quadroParaVerErro[j], k);
      } else {
        quadroParaVerErro[j] = ManipularBits.adicionarBit0(quadroParaVerErro[j], k);
      } //fim do if
      k--;
    } // fim do for

    tamanho = quadros.size();
    inteiros = tamanho / 32;
    resto = tamanho - (inteiros * 32);
    tamanhoBytes = (int) Math.ceil((double) resto / 8);

    posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } //fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

    int checar = (posicoes.get(quadroParaVerErro.length - 1) + 1) / 8;
    if (checar != 4 && k >= 7) {
      quadroParaVerErro[quadroParaVerErro.length - 1] = ManipularBits
          .deslocarParaDireita(quadroParaVerErro[quadroParaVerErro.length - 1], 32 - checar * 8);
    } //fim do if

    boolean erroQuadro = camadaEnlaceDadosReceptoraControleDeErroQuadroUnico(quadroParaVerErro);

    if (JanelaDeslizante1Bit.sequenciaEstaNaJanela(seqNum)) {

      if (erroQuadro) {
        if (AnimacaoFluxoDeBits.ocorreuErro == true) {
          ocorreuErroGeral = true;

          Platform.runLater(() -> {
            Principal.areaDeTextoHost2
                .appendText("\n" + "O quadro recebido possui erro e nao foi detectado.");
          }); // fim do runLater
        } else {
          Platform.runLater(() -> {
            Principal.areaDeTextoHost2.appendText("\n" + "O quadro recebido nao possui erro.");
          }); // fim do runLater
        } //fim do if

        ultimoNumDeSequenciaAceito = seqNum;
        pacotesRecebidos.put(pacotesRecebidos.size(), quadros);
        JanelaDeslizante1Bit.receberPacote(seqNum);

        if (seqNum == 0) {

          int[] ack = new int[1];
          ack[0] = ManipularBits.adicionarBit0(ack[0], 7);
          int[] ackComControle = camadaEnlaceDadosTransmissoraControleDeErro(ack, 1);
          CamadaFisicaHost2.camadaFisicaTransmissoraAck(ackComControle);

        } else {
          int[] ack = new int[1];
          ack[0] = ManipularBits.adicionarBit1(ack[0], 7);
          int[] ackComControle = camadaEnlaceDadosTransmissoraControleDeErro(ack, 1);
          CamadaFisicaHost2.camadaFisicaTransmissoraAck(ackComControle);
          
        } //fim do if
      } else {

        if (AnimacaoFluxoDeBits.ocorreuErro == true) {

          Platform.runLater(() -> {
            Principal.areaDeTextoHost2
                .appendText("\n" + "O quadro recebido possui erro e foi detectado.");
          }); // fim do runLater
        } //fim do if 
      } //fim do if
    } else {


      if (erroQuadro) {
        if (ultimoNumDeSequenciaAceito == seqNum) {


          if (seqNum == 0) {

            int[] ack = new int[1];
            ack[0] = ManipularBits.adicionarBit0(ack[0], 7);
            int[] ackComControle = camadaEnlaceDadosTransmissoraControleDeErro(ack, 1);
            CamadaFisicaHost2.camadaFisicaTransmissoraAck(ackComControle);

          } else {
            int[] ack = new int[1];
            ack[0] = ManipularBits.adicionarBit1(ack[0], 7);
            int[] ackComControle = camadaEnlaceDadosTransmissoraControleDeErro(ack, 1);
            CamadaFisicaHost2.camadaFisicaTransmissoraAck(ackComControle);
            
          } //fim do if
        } //fim do if
      } else {

      } //fim do if
    } //fim do if



    if (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size() == pacotesRecebidos.size()) {
      try {
        fim.acquire();
      } catch (InterruptedException e) {

      } // fim do try/catch

      List<Map.Entry<Integer, ArrayList<Integer>>> entryList =
          new ArrayList<>(pacotesRecebidos.entrySet());
      Collections.sort(entryList, Comparator.comparing(Map.Entry::getKey));
      ArrayList<Integer> result = new ArrayList<>();
      // Iterar sobre a lista ordenada e adicionar os valores ao ArrayList resultante
      for (Map.Entry<Integer, ArrayList<Integer>> entry : entryList) {
        result.addAll(entry.getValue());
      } // fim do for


      //! funcao para transformar arraylist em int[]
      int[] quadroResultadoFluxo = new int[(int) Math.ceil((double) result.size() / 32)];

      k = 31;
      j = 0;
      for (int i = 0; i < result.size(); i++) {
        if (k == -1) {
          k = 31;
          j++;
        } //fim do if

        if (result.get(i) == 1) {
          quadroResultadoFluxo[j] = ManipularBits.adicionarBit1(quadroResultadoFluxo[j], k);
        } else {
          quadroResultadoFluxo[j] = ManipularBits.adicionarBit0(quadroResultadoFluxo[j], k);
        } //fim do if
        k--;
      } // fim do for

      tamanho = result.size();
      inteiros = tamanho / 32;
      resto = tamanho - (inteiros * 32);
      tamanhoBytes = (int) Math.ceil((double) resto / 8);

      posicoes = new ArrayList<Integer>();
      for (int i = 0; i < inteiros; i++) {
        posicoes.add(31);
      } //fim do for
      posicoes.add((tamanhoBytes * 8) - 1);

      checar = (posicoes.get(quadroResultadoFluxo.length - 1) + 1) / 8;
      if (checar != 4 && k >= 7) {
        quadroResultadoFluxo[quadroResultadoFluxo.length - 1] = ManipularBits.deslocarParaDireita(
            quadroResultadoFluxo[quadroResultadoFluxo.length - 1], 32 - checar * 8);
      } //fim do if

      pacotesRecebidos = new HashMap<>();
      JanelaDeslizante1Bit.reset();

      int[] quadroEnquadramento = quadro;

      StringBuilder sb = new StringBuilder();
      sb.append("┏┓        ┓    ┓   ┏┓  ┓      ┳┓\n");
      sb.append("┃ ┏┓┏┳┓┏┓┏┫┏┓ ┏┫┏┓ ┣ ┏┓┃┏┓┏┏┓ ┣┫┏┓┏┏┓┏┓╋┏┓┏┓┏┓\n");
      sb.append("┗┛┗┻┛┗┗┗┻┗┻┗┻ ┗┻┗  ┗┛┛┗┗┗┻┗┗  ┛┗┗ ┗┗ ┣┛┗┗┛┛ ┗┻\n");

      Platform.runLater(() -> {
        Principal.areaDeTextoHost2.appendText("\n\n" + sb.toString());
      }); // fim do runLater

      int[] quadroControleDeErro = camadaEnlaceDadosReceptoraControleDeErro(quadroResultadoFluxo);
      if (erro == true) {
        Principal.areaDeTextoHost2.appendText("\n" + "Erro na transmissao" + "\n");
      } else if (erro == false && ocorreuErroGeral == true) {
        Principal.areaDeTextoHost2
            .appendText("\n" + "Erro nao detectado pelo controle de erro" + "\n");
      } //fim do if
      if (erro == true) {
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n" + "Erro na transmissao" + "\n");
          StackPane pane = new StackPane();
          Image detectado = new Image("/img/detectado.png");
          ImageView imageView = new ImageView(detectado);
          imageView.setPreserveRatio(true);
          imageView.setFitWidth(800);
          Image voltar = new Image("/img/voltar.png");
          ImageView imageViewVoltar = new ImageView(voltar);
          imageViewVoltar.setPreserveRatio(true);
          imageViewVoltar.setFitWidth(150);
          imageViewVoltar.setTranslateX(-270);
          imageViewVoltar.setTranslateY(100);
          imageViewVoltar.setCursor(Cursor.HAND);
          imageViewVoltar.setOnMouseClicked(e -> {
            Principal.raiz.getChildren().remove(pane);
            Principal.entradaDeTexto.setDisable(false);
          });
          pane.getChildren().add(imageView);
          pane.getChildren().add(imageViewVoltar);
          pane.layoutXProperty()
              .bind(Principal.raiz.widthProperty().subtract(pane.widthProperty()).divide(2));
          pane.layoutYProperty()
              .bind(Principal.raiz.heightProperty().subtract(pane.heightProperty()).divide(2));
          Principal.raiz.getChildren().add(pane);
        }); // fim do runLater
      } else if (erro == false && ocorreuErroGeral == true) {
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n" + "Erro nao detectado pelo controle de erro" + "\n");

          StackPane pane = new StackPane();
          Image naodetectado = new Image("/img/naodetectado.png");
          ImageView imageView = new ImageView(naodetectado);
          imageView.setPreserveRatio(true);
          imageView.setFitWidth(800);
          Image voltar = new Image("/img/voltar.png");
          ImageView imageViewVoltar = new ImageView(voltar);
          imageViewVoltar.setPreserveRatio(true);
          imageViewVoltar.setFitWidth(150);
          imageViewVoltar.setTranslateX(-270);
          imageViewVoltar.setTranslateY(100);
          imageViewVoltar.setCursor(Cursor.HAND);
          imageViewVoltar.setOnMouseClicked(e -> {
            Principal.raiz.getChildren().remove(pane);
            Principal.entradaDeTexto.setDisable(false);
          });
          pane.getChildren().add(imageView);
          pane.getChildren().add(imageViewVoltar);
          pane.layoutXProperty()
              .bind(Principal.raiz.widthProperty().subtract(pane.widthProperty()).divide(2));
          pane.layoutYProperty()
              .bind(Principal.raiz.heightProperty().subtract(pane.heightProperty()).divide(2));
          Principal.raiz.getChildren().add(pane);
        }); // fim do runLater
      } else {
        quadroEnquadramento = camadaEnlaceDadosReceptoraEnquadramento(quadroControleDeErro);
      } //fim do if
      if (ocorreuErroGeral == false) {
        cdar = new CamadaDeAplicacaoHost2();
        cdar.camadaDeAplicacaoReceptora(quadroEnquadramento);
      } //fim do if
    } //fim do if
  } //fim do metodo camadaEnlaceDadosReceptoraJanelaDeslizanteUmBit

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
      } //fim do if
    } //fim do for

    // Criar um novo array com tamanho igual ao numero de elementos nao vazios
    int[] novoArray = new int[contador];

    // Copiar os elementos nao vazios para o novo array
    int indice = 0;
    for (int i = 0; i < array.length; i++) {
      if (array[i] != 0) {
        novoArray[indice++] = array[i];
      } //fim do if
    } //fim do for
    return novoArray;
  }//fim do metodo removerElementosVazios

  /* ***************************************************************
  * Metodo: encontrarResto
  * Funcao: Metodo que encontra o resto da divisao entre dois numeros.
  * Parametros: String divisorStr, String dividendoStr
  * Retorno: String
  *************************************************************** */
  public static String encontrarResto(String divisorStr, String dividendoStr) {
    while (dividendoStr.length() >= divisorStr.length()) {
      // Calcula o resultado da operacao XOR entre o divisor e o dividendo
      String resultadoXOR = xor(dividendoStr.substring(0, divisorStr.length()), divisorStr);

      // Remove os zeros a esquerda do resultado
      while (resultadoXOR.charAt(0) == '0' && resultadoXOR.length() > 1) {
        resultadoXOR = resultadoXOR.substring(1);
      } //fim do while

      // Atualiza o dividendo para o resultado do XOR
      dividendoStr = resultadoXOR + dividendoStr.substring(divisorStr.length());
    } //fim do while

    // O que resta no dividendo e o resto da divisao
    return dividendoStr;
  }//fim do metodo encontrarResto

  /* ***************************************************************
  * Metodo: xor
  * Funcao: Metodo que realiza a operacao XOR bit a bit entre duas strings.
  * Parametros: String a, String b
  * Retorno: String
  *************************************************************** */
  public static String xor(String a, String b) {
    // Certifique-se de que as strings tem o mesmo comprimento
    int tamanhoMaximo = Math.max(a.length(), b.length());
    a = leftPad(a, tamanhoMaximo, '0');
    b = leftPad(b, tamanhoMaximo, '0');

    StringBuilder resultado = new StringBuilder();
    for (int i = 0; i < tamanhoMaximo; i++) {
      // Faz a operacao XOR bit a bit
      if (a.charAt(i) == b.charAt(i))
        resultado.append('0');
      else
        resultado.append('1');
    } //fim do for
    return resultado.toString();
  }//fim do metodo xor

  /* ***************************************************************
  * Metodo: leftPad
  * Funcao: Metodo para adicionar zeros a esquerda para igualar o comprimento das strings.
  * Parametros: String str, int tamanho, char caractere
  * Retorno: String
  *************************************************************** */
  public static String leftPad(String str, int tamanho, char caractere) {
    StringBuilder padString = new StringBuilder(str);
    while (padString.length() < tamanho) {
      padString.insert(0, caractere);
    } //fim do while
    return padString.toString();
  }//fim do metodo leftPad

  /* ***************************************************************
  * Metodo: sobrepor
  * Funcao: Metodo para substituir uma substring por outra em um StringBuilder.
  * Parametros: StringBuilder sb, String substituta
  * Retorno: void
  *************************************************************** */
  public static void sobrepor(StringBuilder sb, String substituta) {
    int startIndex = sb.length() - substituta.length();
    for (int i = 0; i < substituta.length(); i++) {
      sb.setCharAt(startIndex + i, substituta.charAt(i));
    } //fim do for
  }//fim do metodo sobrepor

  /* ***************************************************************
  * Metodo: adicionarNumeros
  * Funcao: Metodo para adicionar os numeros de um StringBuilder a um ArrayList.
  * Parametros: StringBuilder sb, ArrayList<Integer> arrayList
  * Retorno: void
  *************************************************************** */
  public static void adicionarNumeros(StringBuilder sb, ArrayList<Integer> arrayList) {
    for (int i = 0; i < sb.length(); i++) {
      char c = sb.charAt(i);
      int numero = Character.getNumericValue(c);
      arrayList.add(numero);
    } //fim do for
  }//fim do metodo adicionarNumeros

  /* ***************************************************************
  * Metodo: calcularPotencias
  * Funcao: Metodo para calcular as potencias de 2 de um numero.
  * Parametros: ArrayList<Integer> input
  * Retorno: ArrayList<ArrayList<Integer>>
  *************************************************************** */
  public static ArrayList<ArrayList<Integer>> calcularPotencias(ArrayList<Integer> input) {
    ArrayList<ArrayList<Integer>> resultado = new ArrayList<>();

    for (int i = 0; i < input.size(); i++) {
      int numero = i + 1;

      // Verifica se o numero e uma potencia de 2
      if ((numero & (numero - 1)) == 0) {
        resultado.add(new ArrayList<>()); // Adiciona uma lista vazia para potencias de 2
        continue;
      } //fim do if

      ArrayList<Integer> potencias = new ArrayList<>();

      int potencia = 1; // 2^0
      while (numero > 0) {
        if ((numero & 1) == 1) {
          potencias.add(potencia);
        } //fim do if
        potencia *= 2; // proxima potencia de 2
        numero >>= 1; // desloca os bits para a direita
      } //fim do while

      resultado.add(potencias);
    } //fim do for
    return resultado;
  }//fim do metodo calcularPotencias

  /* ***************************************************************
  * Metodo: criarArrayListDePosicoes
  * Funcao: Metodo para criar um ArrayList de posicoes.
  * Parametros: ArrayList<ArrayList<Integer>> potenciasPorPosicao
  * Retorno: ArrayList<ArrayList<Integer>>
  *************************************************************** */
  public static ArrayList<ArrayList<Integer>> criarArrayListDePosicoes(
      ArrayList<ArrayList<Integer>> potenciasPorPosicao) {
    Map<Integer, ArrayList<Integer>> mapDePotencias = new HashMap<>();

    for (int i = 0; i < potenciasPorPosicao.size(); i++) {
      for (int potencia : potenciasPorPosicao.get(i)) {
        mapDePotencias.computeIfAbsent(potencia, k -> new ArrayList<>()).add(i + 1);
      } //fim do for
    } //fim do for

    ArrayList<ArrayList<Integer>> resultado = new ArrayList<>();

    // Ordenar as potencias e adicionar ao resultado final
    mapDePotencias.entrySet().stream().sorted(Map.Entry.comparingByKey())
        .forEach(entry -> resultado.add(entry.getValue()));

    return resultado;
  }//fim do metodo criarArrayListDePosicoes

  /* ***************************************************************
  * Metodo: calcularR
  * Funcao: Metodo para calcular o valor de r.
  * Parametros: int m
  * Retorno: int
  *************************************************************** */
  public static int calcularR(int m) {
    int r = 0;
    while (Math.pow(2, r) < m + r + 1) {
      r++;
    } //fim do while
    return r;
  }//fim do metodo calcularR

  /* ***************************************************************
  * Metodo: atualizarArrayList
  * Funcao: Metodo para atualizar um ArrayList.
  * Parametros: ArrayList<ArrayList<Integer>> resultado, ArrayList<Integer> Y
  * Retorno: void
  *************************************************************** */
  public static void atualizarArrayList(ArrayList<ArrayList<Integer>> resultado,
      ArrayList<Integer> Y) {
    for (int i = 0; i < resultado.size(); i++) {
      ArrayList<Integer> posicoes = resultado.get(i);
      int contagemUns = 0;
      for (int posicao : posicoes) {
        if (Y.get(posicao - 1) == 1) {
          contagemUns++;
        } //fim do if
      } //fim do for
        // Se o numero de uns for impar, adiciona 1; caso contrario, adiciona 0
      Y.set((int) (Math.pow(2, i) - 1), contagemUns % 2 == 1 ? 1 : 0);
    } //fim do for
  }//fim do metodo atualizarArrayList

  /* ***************************************************************
  * Metodo: verificarBitParidade
  * Funcao: Metodo para verificar o bit de paridade.
  * Parametros: ArrayList<ArrayList<Integer>> resultado, ArrayList<Integer> Y
  * Retorno: void
  *************************************************************** */
  public static void verificarBitParidade(ArrayList<ArrayList<Integer>> resultado,
      ArrayList<Integer> Y) {
    for (int i = 0; i < resultado.size(); i++) {
      ArrayList<Integer> posicoes = resultado.get(i);
      int contagemUns = 0;
      for (int posicao : posicoes) {
        if (Y.get(posicao - 1) == 1) {
          contagemUns++;
        } //fim do if
      } //fim do for
        // Verifica se o bit de paridade inserido esta correto
      if (contagemUns % 2 == 0 && Y.get((int) (Math.pow(2, i) - 1)) == 0) {
      } else if (contagemUns % 2 == 1 && Y.get((int) (Math.pow(2, i) - 1)) == 1) {
      } else {
        erro = true;
      } //fim do if
    } //fim do for
  }//fim do metodo verificarBitParidade

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErro
  * Funcao: Metodo para implementar o controle de erro.
  * Parametros: int quadro[], int size
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosTransmissoraControleDeErro(int quadro[], int size) {
    StringBuilder sb = new StringBuilder();
    sb.append("┏┓        ┓    ┓   ┏┓  ┓      ┏┳┓          •\n");
    sb.append("┃ ┏┓┏┳┓┏┓┏┫┏┓ ┏┫┏┓ ┣ ┏┓┃┏┓┏┏┓  ┃ ┏┓┏┓┏┓┏┏┳┓┓┏┏┏┓┏┓┏┓\n");
    sb.append("┗┛┗┻┛┗┗┗┻┗┻┗┻ ┗┻┗  ┗┛┛┗┗┗┻┗┗   ┻ ┛ ┗┻┛┗┛┛┗┗┗┛┛┗┛┛ ┗┻");

    Platform.runLater(() -> {
      Principal.areaDeTextoHost2.appendText("\n\n" + sb.toString());
    }); // fim do runLater

    int[] quadroErro = null;
    switch (tipoDeControleDeErro) {
      case 0: //bit de paridade par
        quadroErro = camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar(quadro, size);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n\n" + "Ack Controle de erro: Bit Paridade (Par)" + "\n");
        }); // fim do runLater
        break;
      case 1: //bit de paridade impar
        quadroErro = camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar(quadro, size);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n\n" + "Ack Controle de erro: Bit Paridade (Impar)" + "\n");
        }); // fim do runLater
        break;
      case 2: //CRC
        quadroErro = camadaEnlaceDadosTransmissoraControleDeErroCRC(quadro, size);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n\n" + "Ack Controle de erro: CRC" + "\n");
        }); // fim do runLater
        break;
      case 3: //codigo de Hamming
        quadroErro = camadaEnlaceDadosTransmissoraControleDeErroCodigoDeHamming(quadro, size);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n\n" + "Ack Controle de erro: Codigo de Hamming" + "\n");
        }); // fim do runLater
        break;
    }//fim do switch/case

    if (tipoDeEnquadramento != 3) {
      for (int i = 0; i < quadroErro.length; i++) {
        int num = quadroErro[i];
        int posicao = i;
        try {
          Thread.sleep(20);
        } catch (InterruptedException e) {

        } // fim do try/catch
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n" + "Ack com Controle de Erro" + "[" + posicao
              + "]" + ": " + ManipularBits.mostrarBits(num));
        }); // fim do runLater
      } // fim do for
    } // fim do if

    return quadroErro;
  }// fim do metodo camadaEnlaceDadosTransmissoraControleDeErro

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErroCodigoDeHamming
  * Funcao: Metodo para implementar o controle de erro com codigo de Hamming.
  * Parametros: int quadro[], int size
  * Retorno: int[]
  *************************************************************** */
  private int[] camadaEnlaceDadosTransmissoraControleDeErroCodigoDeHamming(int[] quadro, int size) {
    ArrayList<Integer> posicaoQuadros = new ArrayList<Integer>();
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadrosHamming = new ArrayList<Integer>();
    int posicao = 1;
    ArrayList<Integer> posicaoAck = new ArrayList<Integer>();
    posicaoAck.add(size);

    int quantidade = 0;
    int y = 0;
    posicao = 1;

    for (int i = 0; i < quadro.length; i++) {
      int numeroAi = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1;
      if (quadro[0] == 0) {
        numeroAi = 7;
      } //fim do if
      for (int x = numeroAi; x >= 0; x--) {
        int bitLido = ManipularBits.lerBit(quadro[i], x);
        if ((posicao & (posicao - 1)) == 0 && posicao != 0) {
          // O numero e uma potencia de 2
          while ((posicao & (posicao - 1)) == 0 && posicao != 0) {
            quadros.add(5);
            posicao++;
          } //fim do while
          quadros.add(bitLido);
          posicao++;
        } else {
          // O numero nao e uma potencia de 2
          quadros.add(bitLido);
          posicao++;
        } //fim do if
        quantidade++;

        if (y < posicaoAck.size()) {
          if (quantidade == posicaoAck.get(y)) {
            ArrayList<ArrayList<Integer>> resultadoK = calcularPotencias(quadros);
            ArrayList<ArrayList<Integer>> posicoesParidade = criarArrayListDePosicoes(resultadoK);

            atualizarArrayList(posicoesParidade, quadros);

            quadrosHamming.addAll(quadros);
            posicaoQuadros.add(quadrosHamming.size());
            posicao = 1;
            quadros.clear();
            y++;
          } // fim do if
        } //fim do if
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
      } //fim do if

      if (quadrosHamming.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      } //fim do if
      k--;
    } // fim do for

    int tamanho = posicaoQuadros.get(posicaoQuadros.size() - 1) + 1;
    int inteiros = tamanho / 32;
    int resto1 = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto1 / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } //fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

    int checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } //fim do if

    ackPosicao = posicaoQuadros;
    return quadroControleDeErro;
  } // fim do metodo camadaEnlaceDadosTransmissoraControleDeErroCodigoDeHamming

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErroCRC
  * Funcao: Metodo para implementar o controle de erro com CRC.
  * Parametros: int quadro[], int size
  * Retorno: int[]
  *************************************************************** */
  private int[] camadaEnlaceDadosTransmissoraControleDeErroCRC(int[] quadro, int size) {
    ArrayList<Integer> posicaoQuadros = new ArrayList<Integer>();
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    String Polinomio = "100000100110000010001110110110111";
    StringBuilder quadroString = new StringBuilder();
    ArrayList<Integer> posicaoAck = new ArrayList<Integer>();
    posicaoAck.add(size);

    int quantidade = 0;
    int y = 0;

    for (int i = 0; i < quadro.length; i++) {
      int numeroAi = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1;
      if (quadro[0] == 0) {
        numeroAi = 7;
      } //fim do if
      for (int x = numeroAi; x >= 0; x--) {
        int bitLido = ManipularBits.lerBit(quadro[i], x);
        quadroString.append(bitLido);
        quantidade++;

        if (y < posicaoAck.size()) {
          if (quantidade == posicaoAck.get(y)) {
            quadroString.append("00000000000000000000000000000000"); //32 zeros
            String resto = encontrarResto(Polinomio, quadroString.toString());
            sobrepor(quadroString, resto);
            adicionarNumeros(quadroString, quadros);
            posicaoQuadros.add(quadros.size());
            quadroString = new StringBuilder();
            y++;
          } // fim do if
        } //fim do if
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
      } //fim do if

      if (quadros.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      } //fim do if
      k--;
    } // fim do for

    int tamanho = posicaoQuadros.get(posicaoQuadros.size() - 1);
    int inteiros = tamanho / 32;
    int resto1 = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto1 / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } //fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

    int checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } //fim do if

    ackPosicao = posicaoQuadros;

    return quadroControleDeErro;
  } // fim do metodo camadaEnlaceDadosTransmissoraControleDeErroCRC

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar
  * Funcao: Metodo para implementar o controle de erro com bit de paridade impar.
  * Parametros: int quadro[], int size
  * Retorno: int[]
  *************************************************************** */
  private int[] camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar(int[] quadro,
      int size) {
    ArrayList<Integer> posicaoQuadros = new ArrayList<Integer>();
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    int numerosParidade = 0;
    ArrayList<Integer> posicaoAck = new ArrayList<Integer>();
    posicaoAck.add(size);

    int quantidade = 0;
    int y = 0;

    for (int i = 0; i < quadro.length; i++) {
      int numeroAi = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1;
      if (quadro[0] == 0) {
        numeroAi = 7;
      } //fim do if
      for (int x = numeroAi; x >= 0; x--) {
        int bitLido = ManipularBits.lerBit(quadro[i], x);
        quadros.add(bitLido);
        quantidade++;

        if (bitLido == 1) {
          numerosParidade++;
        } // fim do if

        if (y < posicaoAck.size()) {
          if (quantidade == posicaoAck.get(y)) {
            posicaoQuadros.add(quadros.size());

            if (numerosParidade % 2 == 0) {
              quadros.add(1);
            } else {
              quadros.add(0);
            } // fim do if
            numerosParidade = 0;
            y++;
          } // fim do if
        } //fim do if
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
      } //fim do if

      if (quadros.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      } //fim do if
      k--;
    } // fim do for

    int tamanho = posicaoQuadros.get(posicaoQuadros.size() - 1) + 1;
    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } //fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

    int checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } //fim do if

    ackPosicao = posicaoQuadros;

    return quadroControleDeErro;
  } // fim do metodo camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar
  * Funcao: Metodo para implementar o controle de erro com bit de paridade par.
  * Parametros: int quadro[], int size
  * Retorno: int[]
  *************************************************************** */
  private int[] camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar(int[] quadro, int size) {
    ArrayList<Integer> posicaoQuadros = new ArrayList<Integer>();
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    int numerosParidade = 0;
    ArrayList<Integer> posicaoAck = new ArrayList<Integer>();
    posicaoAck.add(size);

    int quantidade = 0;
    int y = 0;

    for (int i = 0; i < quadro.length; i++) {
      int numeroAi = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1;
      if (quadro[0] == 0) {
        numeroAi = 7;
      } //fim do if
      for (int x = numeroAi; x >= 0; x--) {
        int bitLido = ManipularBits.lerBit(quadro[i], x);
        quadros.add(bitLido);
        quantidade++;

        if (bitLido == 1) {
          numerosParidade++;
        } // fim do if

        if (y < posicaoAck.size()) {
          if (quantidade == posicaoAck.get(y)) {
            posicaoQuadros.add(quadros.size());

            if (numerosParidade % 2 == 0) {
              quadros.add(0);
            } else {
              quadros.add(1);
            } // fim do if
            numerosParidade = 0;
            y++;
          } // fim do if
        } //fim do if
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
      } //fim do if

      if (quadros.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      } //fim do if
      k--;
    } // fim do for

    int tamanho = posicaoQuadros.get(posicaoQuadros.size() - 1) + 1;
    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } //fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

    int checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } //fim do if

    ackPosicao = posicaoQuadros;

    return quadroControleDeErro;
  } // fim do metodo camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErroQuadroUnico
  * Funcao: Metodo para verificar o controle de erro em um quadro unico.
  * Parametros: int quadro[]
  * Retorno: boolean
  *************************************************************** */
  public static boolean camadaEnlaceDadosReceptoraControleDeErroQuadroUnico(int quadro[]) {
    boolean quadroErro = true;

    switch (tipoDeControleDeErro) {
      case 0: //bit de paridade par
        quadroErro = camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeParBoolean(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n" + "Controle de Erro: Bit de Paridade (Par) do quadro único" + "\n");
        }); // fim do runLater
        break;
      case 1: //bit de paridade impar
        quadroErro = camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImparBoolean(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText(
              "\n" + "Controle de Erro: Bit de Paridade (Impar) do quadro único" + "\n");
        }); // fim do runLater
        break;
      case 2: //CRC
        quadroErro = camadaEnlaceDadosReceptoraControleDeErroCRCBoolean(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n" + "Controle de Erro: CRC do quadro único" + "\n");
        }); // fim do runLater
        break;
      case 3: //codigo de hamming
        quadroErro = camadaEnlaceDadosReceptoraControleDeErroCodigoDeHammingBoolean(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n" + "Controle de Erro: Codigo de Hamming do quadro único" + "\n");
        }); // fim do runLater
        break;
    }//fim do switch/case

    return quadroErro;
  }//fim do metodo camadaEnlaceDadosReceptoraControleDeErroQuadroUnico


  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeParBoolean
  * Funcao: Metodo para verificar o controle de erro com bit de paridade par.
  * Parametros: int quadro[]
  * Retorno: boolean
  *************************************************************** */
  public static boolean camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeParBoolean(
      int quadro[]) {
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadroSemControleDeErro = new ArrayList<Integer>();
    int numerosParidade = 0;

    int tamanho = CamadaEnlaceDadosHost1.posicaoFimDeQuadro
        .get(CamadaEnlaceDadosHost1.posicaoFimDeQuadro.size() - 1) + 1;
    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    }
    posicoes.add((tamanhoBytes * 8) - 1);

    for (int i = 0; i < quadro.length; i++) {
      for (int j = posicoes.get(i); j >= 0; j--) {
        int bitLido = ManipularBits.lerBit(quadro[i], j);
        quadros.add(bitLido);
      } // fim do for
    } // fim do for

    int x = 0;

    for (int i = 0; i < quadros.size(); i++) {
      if (x < CamadaEnlaceDadosHost1.posicaoFimDeQuadro.size()) {
        if (i <= CamadaEnlaceDadosHost1.posicaoFimDeQuadro.get(x)) {
          if (i != CamadaEnlaceDadosHost1.posicaoFimDeQuadro.get(x)) {
            quadroSemControleDeErro.add(quadros.get(i));
          } else {
          } //fim do if
          if (quadros.get(i) == 1) {
            numerosParidade++;
          } // fim do if

          if (i == CamadaEnlaceDadosHost1.posicaoFimDeQuadro.get(x)) {
            if (numerosParidade % 2 == 0) {
            } else {
              return false;
            } // fim do if
            numerosParidade = 0;
            x++;
          } //fim do if
        } //fim do if
      } //fim do if
    } // fim do for

    return true;

  }//fim do metodo camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeParBoolean

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImparBoolean
  * Funcao: Metodo para verificar o controle de erro com bit de paridade impar.
  * Parametros: int quadro[]
  * Retorno: boolean
  *************************************************************** */
  public static boolean camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImparBoolean(
      int quadro[]) {
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadroSemControleDeErro = new ArrayList<Integer>();
    int numerosParidade = 0;

    int tamanho = CamadaEnlaceDadosHost1.posicaoFimDeQuadro
        .get(CamadaEnlaceDadosHost1.posicaoFimDeQuadro.size() - 1) + 1;
    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    }
    posicoes.add((tamanhoBytes * 8) - 1);

    for (int i = 0; i < quadro.length; i++) {
      for (int j = posicoes.get(i); j >= 0; j--) {
        int bitLido = ManipularBits.lerBit(quadro[i], j);
        quadros.add(bitLido);
      } // fim do for
    } // fim do for

    if (quadros.size() % 8 != 0) {
    } //fim do if

    int x = 0;

    for (int i = 0; i < quadros.size(); i++) {
      if (x < CamadaEnlaceDadosHost1.posicaoFimDeQuadro.size()) {
        if (i <= CamadaEnlaceDadosHost1.posicaoFimDeQuadro.get(x)) {
          if (i != CamadaEnlaceDadosHost1.posicaoFimDeQuadro.get(x)) {
            quadroSemControleDeErro.add(quadros.get(i));
          } else {
          } //fim do if
          if (quadros.get(i) == 1) {
            numerosParidade++;
          } // fim do if

          if (i == CamadaEnlaceDadosHost1.posicaoFimDeQuadro.get(x)) {
            if (numerosParidade % 2 == 0) {
              return false;
            } else {
            } // fim do if
            numerosParidade = 0;
            x++;
          } //fim do if
        } //fim do if
      } //fim do if
    } // fim do for

    return true;
  }//fim do metodo camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImparBoolean

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErroCRCBoolean
  * Funcao: Metodo para verificar o controle de erro com CRC.
  * Parametros: int quadro[]
  * Retorno: boolean
  *************************************************************** */
  public static boolean camadaEnlaceDadosReceptoraControleDeErroCRCBoolean(int quadro[]) {
    String Polinomio = "100000100110000010001110110110111";
    StringBuilder quadroString = new StringBuilder();

    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadroSemControleDeErro = new ArrayList<Integer>();

    int tamanho = CamadaEnlaceDadosHost1.posicaoFimDeQuadro
        .get(CamadaEnlaceDadosHost1.posicaoFimDeQuadro.size() - 1);
    int inteiros = tamanho / 32;
    int resto1 = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto1 / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } //fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

    for (int i = 0; i < quadro.length; i++) {
      for (int j = posicoes.get(i); j >= 0; j--) {
        int bitLido = ManipularBits.lerBit(quadro[i], j);
        quadros.add(bitLido);
      } // fim do for
    } // fim do for

    int x = 0;

    for (int i = 0; i < quadros.size(); i++) {
      if (x < CamadaEnlaceDadosHost1.posicaoFimDeQuadro.size()) {
        if (i <= CamadaEnlaceDadosHost1.posicaoFimDeQuadro.get(x)) {
          if (i < CamadaEnlaceDadosHost1.posicaoFimDeQuadro.get(x) - 32) {
            quadroSemControleDeErro.add(quadros.get(i));
          } //fim do if

          if (i != CamadaEnlaceDadosHost1.posicaoFimDeQuadro.get(x)) { // ESSE IF SEPA NEM FUNCIONA / precisa
            quadroString.append(quadros.get(i));
          } //fim do if

          if (i == CamadaEnlaceDadosHost1.posicaoFimDeQuadro.get(x) - 1) {
            //REALIZAR CALCULO PARA VER SE O RESTO TAH CERTO
            String resto = encontrarResto(Polinomio, quadroString.toString());

            for (int l = 0; l < resto.length(); l++) {
              // Verifica se o caractere atual e diferente de '0'
              if (resto.charAt(l) != '0') {
                return false;
                //break; // Se encontrar um caractere diferente de '0', interrompe o loop
              } //fim do if
            } //fim do for

            // Se nao encontrou nenhum caractere diferente de '0', imprime "TUDO CERTO NAO TEM ERRO"
            if (!erro) {
            } //fim do if
            quadroString = new StringBuilder();
            x++;
          } //fim do if
        } //fim do if
      } //fim do if
    } // fim do for

    return true;
  }//fim do metodo camadaEnlaceDadosReceptoraControleDeErroCRCBoolean

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErroCodigoDeHammingBoolean
  * Funcao: Metodo para verificar o controle de erro com codigo de Hamming.
  * Parametros: int quadro[]
  * Retorno: boolean
  *************************************************************** */
  public static boolean camadaEnlaceDadosReceptoraControleDeErroCodigoDeHammingBoolean(
      int quadro[]) {
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadroSemControleDeErro = new ArrayList<Integer>();
    ArrayList<Integer> quadroHamming = new ArrayList<Integer>();

    int tamanho = CamadaEnlaceDadosHost1.posicaoFimDeQuadro
        .get(CamadaEnlaceDadosHost1.posicaoFimDeQuadro.size() - 1) + 1;
    int inteiros = tamanho / 32;
    int resto1 = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto1 / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } //fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

    for (int i = 0; i < quadro.length; i++) {
      for (int j = posicoes.get(i); j >= 0; j--) {
        int bitLido = ManipularBits.lerBit(quadro[i], j);
        quadros.add(bitLido);
      } // fim do for
    } // fim do for

    int x = 0;

    int posicao = 1;

    for (int i = 0; i < quadros.size(); i++) {
      if (x < CamadaEnlaceDadosHost1.posicaoFimDeQuadro.size()) {
        if (i <= CamadaEnlaceDadosHost1.posicaoFimDeQuadro.get(x)) {
          if (i < CamadaEnlaceDadosHost1.posicaoFimDeQuadro.get(x)
              && !((posicao & (posicao - 1)) == 0 && posicao != 0)) {
            quadroSemControleDeErro.add(quadros.get(i));
          } //fim do if

          posicao++;

          if (i != CamadaEnlaceDadosHost1.posicaoFimDeQuadro.get(x)) { // ESSE IF SEPA NEM FUNCIONA / precisa
            quadroHamming.add(quadros.get(i));
          } //fim do if

          if (i == CamadaEnlaceDadosHost1.posicaoFimDeQuadro.get(x) - 1) {
            //REALIZAR CALCULO PARA VER SE O RESTO TAH CERTO

            ArrayList<ArrayList<Integer>> resultadoK = calcularPotencias(quadroHamming);
            ArrayList<ArrayList<Integer>> posicoesParidade = criarArrayListDePosicoes(resultadoK);

            boolean boleano = verificarBitParidadeBoolean(posicoesParidade, quadroHamming);
            if (boleano == false) {
              return false;
            } else {
              return true;
            }

          } //fim do if
        } //fim do if
      } //fim do if
    } // fim do for

    return true;
  }//fim do metodo camadaEnlaceDadosReceptoraControleDeErroCodigoDeHammingBoolean

  /* ***************************************************************
  * Metodo: verificarBitParidadeBoolean
  * Funcao: Metodo para verificar o bit de paridade.
  * Parametros: ArrayList<ArrayList<Integer>> resultado, ArrayList<Integer> Y
  * Retorno: boolean
  *************************************************************** */
  public static boolean verificarBitParidadeBoolean(ArrayList<ArrayList<Integer>> resultado,
      ArrayList<Integer> Y) {
    for (int i = 0; i < resultado.size(); i++) {
      ArrayList<Integer> posicoes = resultado.get(i);
      int contagemUns = 0;
      for (int posicao : posicoes) {
        if (Y.get(posicao - 1) == 1) {
          contagemUns++;
        } //fim do if
      } //fim do for
        // Verifica se o bit de paridade inserido esta correto
      if (contagemUns % 2 == 0 && Y.get((int) (Math.pow(2, i) - 1)) == 0) {
      } else if (contagemUns % 2 == 1 && Y.get((int) (Math.pow(2, i) - 1)) == 1) {
      } else {
        return false;
      } //fim do if
    } //fim do for
    return true;
  }//fim do metodo verificarBitParidadeBoolean

  /* ***************************************************************
  * Metodo: arrayListDeBitsParaInt
  * Funcao: Metodo para transformar um arraylist de bits em um inteiro.
  * Parametros: ArrayList<Integer> bitList
  * Retorno: int
  *************************************************************** */
  public static int arrayListDeBitsParaInt(ArrayList<Integer> bitList) {
    int numero = 0;
    int tamanho = bitList.size();

    // Percorrer a lista de bits e calcular o valor inteiro
    for (int i = 0; i < tamanho; i++) {
      numero += bitList.get(i) * Math.pow(2, tamanho - 1 - i);
    } //fim do for

    return numero;
  } //fim do metodo arrayListDeBitsParaInt
}//fim da classe CamadaEnlaceDadosHost2
