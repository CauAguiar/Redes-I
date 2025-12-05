/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 25/04/2024
* Ultima alteracao.: 19/06/2024
* Nome.............: CamadaEnlaceDadosHost1.java
* Funcao...........: Classe que implementa a camada de enlace de dados transmissora.
*************************************************************** */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Semaphore;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class CamadaEnlaceDadosHost1 {
  private static CamadaFisicaHost1 cft;
  public static int tipoDeEnquadramento = 0;
  public static int tipoDeControleDeErro = 0;
  public static ArrayList<Integer> posicaoFimDeQuadro = new ArrayList<Integer>();
  public static ArrayList<Integer> posicaoFimDeQuadroCopia = new ArrayList<Integer>();
  public static ArrayList<Integer> posicaoFimDeQuadroFluxo = new ArrayList<Integer>();
  static Map<Integer, int[]> buffer = new HashMap<>();
  final static ObservableList<Temporizador> temporizadores = FXCollections.observableArrayList();
  final static TreeMap<String, Temporizador> temporizadorMap = new TreeMap<>();
  static int num = -1;
  static int numAntes = -1;
  static volatile boolean threadChecar = true;
  private static boolean erro;
  static int tipoDeJanelaDeslizante = 2;
  static Thread threadAtual;
  static int tamanhoDaSequencia;
  static boolean ackChecando = true;
  static int vamosControlar = 0;

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissora
  * Funcao: Metodo que implementa a camada de enlace de dados transmissora.
  * Parametros: int quadro[]
  * Retorno: void
  *************************************************************** */
  public void camadaEnlaceDadosTransmissora(int quadro[]) {
    JanelaDeslizanteGoBackN.reset();
    JanelaDeslizanteRetransmissaoSeletiva.reset();
    JanelaDeslizante1Bit.reset();
    posicaoFimDeQuadro = new ArrayList<Integer>();
    posicaoFimDeQuadroCopia = new ArrayList<Integer>();
    posicaoFimDeQuadroFluxo = new ArrayList<Integer>();
    JanelaDeslizanteGoBackN.comecarJanela(4);
    JanelaDeslizanteRetransmissaoSeletiva.comecarJanela(4);
    buffer = new HashMap<>();
    temporizadorMap.clear();
    threadChecar = true;
    CamadaFisicaHost1.threadChecar = true;
    MeioDeComunicacao.controleDoMeio = new Semaphore(1);
    CamadaFisicaHost2.erro = false;
    temporizadores.clear();
    num = -1;
    numAntes = -1;
    if (tipoDeJanelaDeslizante == 0) {
      num = 0;
      numAntes = 0;
    }
    cft = null;
    CamadaFisicaHost1.mdc = null;
    MeioDeComunicacao.cfr = null;
    CamadaFisicaHost2.cedr = null;
    CamadaEnlaceDadosHost2.erro = false;
    CamadaEnlaceDadosHost2.pacotesRecebidos = new HashMap<>(); 
    CamadaEnlaceDadosHost2.ackPosicao = new ArrayList<>();
    CamadaEnlaceDadosHost2.fim = new Semaphore(0);
    CamadaEnlaceDadosHost2.ultimoNumDeSequenciaAceito = -1;
    CamadaEnlaceDadosHost2.ocorreuErroGeral = false;

    StringBuilder sb = new StringBuilder();
    sb.append("┏┓        ┓    ┓   ┏┓  ┓      ┏┳┓          •\n");
    sb.append("┃ ┏┓┏┳┓┏┓┏┫┏┓ ┏┫┏┓ ┣ ┏┓┃┏┓┏┏┓  ┃ ┏┓┏┓┏┓┏┏┳┓┓┏┏┏┓┏┓┏┓\n");
    sb.append("┗┛┗┻┛┗┗┗┻┗┻┗┻ ┗┻┗  ┗┛┛┗┗┗┻┗┗   ┻ ┛ ┗┻┛┗┛┛┗┗┗┛┛┗┛┛ ┗┻\n");

    Platform.runLater(() -> {
      Principal.areaDeTextoHost1.appendText("\n\n" + sb.toString());
    }); // fim do runLater

    if (tipoDeEnquadramento != 3) {
      int[] quadroEnquadramento = camadaEnlaceDadosTransmissoraEnquadramento(quadro);
      int[] quadroControleDeErro = camadaEnlaceDadosTransmissoraControleDeErro(quadroEnquadramento);
      camadaEnlaceDadosTransmissoraControleDeFluxo(quadroControleDeErro);
    } else {
      if (cft == null) {
        cft = new CamadaFisicaHost1();
      }
      CamadaEnlaceDadosHost1.cft.camadaFisicaTransmissora(quadro);
    } // fim do if
  } // fim do metodo camadaEnlaceDadosTransmissora

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramento
  * Funcao: Metodo que implementa o enquadramento da camada de enlace de dados transmissora.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosTransmissoraEnquadramento(int quadro[]) {
    int[] quadroEnquadrado = null;
    switch (tipoDeEnquadramento) {
      case 0: // contagem de caracteres
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n" + "Enquadramento: Contagem de Caracteres" + "\n");
        }); // fim do runLater
        break;
      case 1: // insercao de bytes
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBytes(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1.appendText("\n" + "Enquadramento: Insercao de Bytes" + "\n");
        }); // fim do runLater

        break;
      case 2: // insercao de bits
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1.appendText("\n" + "Enquadramento: Insercao de Bits" + "\n");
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
          Thread.sleep(20);
        } catch (InterruptedException e) {

        } // fim do try/catch
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1.appendText("\n" + "Quadro Enquadrado" + "[" + posicao + "]"
              + ": " + ManipularBits.mostrarBits(num));
        }); // fim do runLater
      } // fim do for
    } // fim do if

    return quadroEnquadrado;
  }// fim do metodo camadaEnlaceTransmissoraEnquadramento

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres
  * Funcao: Metodo que implementa o enquadramento por contagem de caracteres.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres(int quadro[]) {
    int somaBytes = 0;

    for (int i = 0; i < quadro.length; i++) {
      somaBytes += ManipularBits.checarBytesOcupados(quadro[i]);
    } // fim do for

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
        } // fim do if
      } // fim do for

      while (ManipularBits.checarBytesOcupados(quadroEnquadrado[j]) < 3 && !bytes.isEmpty()) {
        quadroEnquadrado[j] = ManipularBits.inserirBitsPos(quadroEnquadrado[j], bytes.get(0), 0);
        bytes.remove(0);
        if (ManipularBits.checarBytesOcupados(quadroEnquadrado[j]) != 3 && !bytes.isEmpty()) {
          quadroEnquadrado[j] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[j], 8);
        } // fim do if
      } // fim do while
      j++;

      while (ManipularBits
          .checarBytesOcupados(quadroEnquadrado[quadroEnquadrado.length - 1]) != numResto
          && !bytes.isEmpty()) {
        if (ManipularBits.checarBytesOcupados(quadroEnquadrado[j]) == 3) {
          j++;
        } // fim do if
        quadroEnquadrado[j] = ManipularBits.inserirBitsPos(quadroEnquadrado[j], bytes.get(0), 0);
        bytes.remove(0);
        if (ManipularBits
            .checarBytesOcupados(quadroEnquadrado[quadroEnquadrado.length - 1]) != numResto
            && ManipularBits.checarBytesOcupados(quadroEnquadrado[j]) != 3) {
          quadroEnquadrado[j] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[j], 8);
        } // fim do if
      } // fim do while
    } // fim do for

    for (int i = 0; i < quadroEnquadrado.length; i++) {
      if (i != quadroEnquadrado.length - 1) {
        quadroEnquadrado[i] = ManipularBits.inserirBitsPos(quadroEnquadrado[i], 52, 24);
      } else {
        quadroEnquadrado[i] = ManipularBits.inserirBitsPos(quadroEnquadrado[i], resto,
            (ManipularBits.checarBytesOcupados(quadroEnquadrado[i]) * 8));
      } // fim do if
    } // fim do for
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
    } // fim do for

    for (int i = 0; i < quadro.length; i++) {
      for (int j = 0; j < ManipularBits.checarBytesOcupados(quadro[i]); j++) {
        if (ManipularBits.lerBits(quadro[i], ((j + 1) * 8) - 1, 8) == flag) {
          somaBytes++;
        } // fim do if
        if (ManipularBits.lerBits(quadro[i], ((j + 1) * 8) - 1, 8) == esc) {
          somaBytes++;
        } // fim do if
      } // fim do for
    } // fim do for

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
            } // fim do if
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
            } // fim do if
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
            } // fim do if

            quadroAux[j] = numero;
            j++;

            if (j % 4 == 0 && contador == true) {
              contador = false;
              quadroAux[j] = flag;
              j++;
            } // fim do if
          } // fim do if
        } // fim do if
      } // fim do for
    } // fim do for

    if (quadroAux[j - 1] != flag) {
      quadroAux[j] = flag;
    } // fim do if

    quadroAux = removerElementosVazios(quadroAux);

    int k = 0;

    for (int i = 0; i < quadroAux.length; i++) {
      if (ManipularBits.checarBytesOcupados(quadroEnquadrado[k]) == 4) {
        k++;
      } // fim do if

      quadroEnquadrado[k] = ManipularBits.inserirBitsPos(quadroEnquadrado[k], quadroAux[i], 0);

      if (ManipularBits.checarBytesOcupados(quadroEnquadrado[k]) != 4) {
        quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 8);
      } // fim do if
    } // fim do for

    quadroEnquadrado = removerElementosVazios(quadroEnquadrado);

    if (ManipularBits.checarBytesOcupados(quadroEnquadrado[quadroEnquadrado.length - 1]) != 4
        && (ManipularBits.lerBits(quadroEnquadrado[quadroEnquadrado.length - 1], 7, 8) == 0)) {
      quadroEnquadrado[quadroEnquadrado.length - 1] =
          ManipularBits.deslocarParaDireita(quadroEnquadrado[quadroEnquadrado.length - 1], 8);
    } // fim do if

    return quadroEnquadrado;
  }// fim do metodo camadaEnlaceDadosTransmissoraInsercaoDeBytes

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits
  * Funcao: Metodo que implementa o enquadramento por insercao de bits.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public static int[] camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits(int quadro[]) {
    int[] quadroEnquadrado = new int[quadro.length / 2 + 1];

    int contador = 0;
    int k = 0;
    int pos = 0;
    int zeros = 0;
    int bits = 0;
    int quantidadeBits = 0;

    for (int i = 0; i < quadro.length; i++) {
      if (i == 0) {
        quadroEnquadrado[k] = ManipularBits.inserirBitsPos(quadroEnquadrado[k], 126, 0); // 01111110 flag
        quantidadeBits = quantidadeBits + 8;
        quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
        pos = 8;
      } // fim do if

      for (int j = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; j >= 0; j--) {
        if (k == quadroEnquadrado.length - 1) {
          bits++;
        } // fim do if
        if (pos == (24 + (zeros))) {
          contador = 0;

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
              quantidadeBits++;
            } else if (l == 7) {
              quadroEnquadrado[k] = ManipularBits.adicionarBit0(quadroEnquadrado[k], 0);
              quantidadeBits++;
            } else {
              quadroEnquadrado[k] = ManipularBits.adicionarBit1(quadroEnquadrado[k], 0);
              quantidadeBits++;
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
              } // fim do if
              pos = 0;
            } // fim do if
          } // fim do for
          posicaoFimDeQuadroCopia.add(quantidadeBits);
        } // fim do if

        if (ManipularBits.lerBit(quadro[i], j) == 1) {
          quadroEnquadrado[k] = ManipularBits.adicionarBit1(quadroEnquadrado[k], 0);
          quantidadeBits++;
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
            quantidadeBits++;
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
          quantidadeBits++;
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
            quantidadeBits++;
          } else if (l == 7) {
            quadroEnquadrado[k] = ManipularBits.adicionarBit0(quadroEnquadrado[k], 0);
            quantidadeBits++;
          } else {
            quadroEnquadrado[k] = ManipularBits.adicionarBit1(quadroEnquadrado[k], 0);
            quantidadeBits++;
          } // fim do if

          if (pos != 31 && l != 7) {
            quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
          } // fim do if

          pos++;

          if (pos == 32) {
            k++;
            if (k == quadroEnquadrado.length && l != 7) { //! l!=7
              quadroEnquadrado = Arrays.copyOf(quadroEnquadrado, quadroEnquadrado.length + 1);
              bits = 0;
            } // fim do if
            pos = 0;
          } // fim do if
        } // fim do for
        posicaoFimDeQuadroCopia.add(quantidadeBits);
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
    int[] quadroErro = null;
    switch (tipoDeControleDeErro) {
      case 0: //bit de paridade par
        quadroErro = camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n\n" + "Controle de erro: Bit Paridade (Par)" + "\n");
        }); // fim do runLater
        break;
      case 1: //bit de paridade impar
        quadroErro = camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n\n" + "Controle de erro: Bit Paridade (Impar)" + "\n");
        }); // fim do runLater
        break;
      case 2: //CRC
        quadroErro = camadaEnlaceDadosTransmissoraControleDeErroCRC(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1.appendText("\n\n" + "Controle de erro: CRC" + "\n");
        }); // fim do runLater
        break;
      case 3: //codigo de Hamming
        quadroErro = camadaEnlaceDadosTransmissoraControleDeErroCodigoDeHamming(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n\n" + "Controle de erro: Codigo de Hamming" + "\n");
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
          Principal.areaDeTextoHost1.appendText("\n" + "Quadro com Controle de Erro" + "[" + posicao
              + "]" + ": " + ManipularBits.mostrarBits(num));
        }); // fim do runLater
      } // fim do for
    } // fim do if

    return quadroErro;
  }// fim do metodo camadaEnlaceDadosTransmissoraControleDeErro

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar
  * Funcao: Metodo que implementa o controle de erro por bit de paridade par.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar(int quadro[]) {
    ArrayList<Integer> posicaoQuadros = new ArrayList<Integer>();
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    int numerosParidade = 0;

    switch (tipoDeEnquadramento) {
      case 0:
        for (int i = 0; i < quadro.length; i++) {
          for (int j = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; j >= 0; j--) {
            int bitLido = ManipularBits.lerBit(quadro[i], j);
            quadros.add(bitLido);

            if (bitLido == 1) {
              numerosParidade++;
            } // fim do if
            if (j == 0) {
              posicaoQuadros.add(quadros.size());

              if (numerosParidade % 2 == 0) {
                quadros.add(0);
              } else {
                quadros.add(1);
              } // fim do if
              numerosParidade = 0;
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

        posicaoFimDeQuadroCopia = posicaoQuadros;
        return quadroControleDeErro;
      case 1:
        int quantidade = 0;

        for (int i = 0; i < quadro.length; i++) {
          for (int x = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; x >= 0; x--) {
            int bitLido = ManipularBits.lerBit(quadro[i], x);
            quadros.add(bitLido);

            if (bitLido == 1) {
              numerosParidade++;
            } // fim do if
            quantidade++;

            if (quantidade == 40) {
              posicaoQuadros.add(quadros.size());

              if (numerosParidade % 2 == 0) {
                quadros.add(0);
              } else {
                quadros.add(1);
              } // fim do if
              numerosParidade = 0;
              quantidade = 0;
            } else if (i == quadro.length - 1 && x == 0) {
              posicaoQuadros.add(quadros.size());

              if (numerosParidade % 2 == 0) {
                quadros.add(0);
              } else {
                quadros.add(1);
              } // fim do if
              numerosParidade = 0;
              quantidade = 0;
            } //fim do if
          } // fim do for
        } // fim do for

        //! funcao para transformar arraylist em int[]
        quadroControleDeErro = new int[(int) Math.ceil((double) quadros.size() / 32)];

        k = 31;
        j = 0;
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

        tamanho = posicaoQuadros.get(posicaoQuadros.size() - 1) + 1;
        inteiros = tamanho / 32;
        resto = tamanho - (inteiros * 32);
        tamanhoBytes = (int) Math.ceil((double) resto / 8);

        posicoes = new ArrayList<Integer>();
        for (int i = 0; i < inteiros; i++) {
          posicoes.add(31);
        } //fim do for
        posicoes.add((tamanhoBytes * 8) - 1);

        checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
        if (checar != 4 && k >= 7) {
          quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
              quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
        } //fim do if

        posicaoFimDeQuadroCopia = posicaoQuadros;
        return quadroControleDeErro;
      case 2:
        quantidade = 0;
        int y = 0;

        for (int i = 0; i < quadro.length; i++) {
          for (int x = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; x >= 0; x--) {
            int bitLido = ManipularBits.lerBit(quadro[i], x);
            quadros.add(bitLido);
            quantidade++;

            if (bitLido == 1) {
              numerosParidade++;
            } // fim do if

            if (y < posicaoFimDeQuadroCopia.size()) {
              if (quantidade == posicaoFimDeQuadroCopia.get(y)) {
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
        quadroControleDeErro = new int[(int) Math.ceil((double) quadros.size() / 32)];

        k = 31;
        j = 0;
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

        tamanho = posicaoQuadros.get(posicaoQuadros.size() - 1) + 1;
        inteiros = tamanho / 32;
        resto = tamanho - (inteiros * 32);
        tamanhoBytes = (int) Math.ceil((double) resto / 8);

        posicoes = new ArrayList<Integer>();
        for (int i = 0; i < inteiros; i++) {
          posicoes.add(31);
        } //fim do for
        posicoes.add((tamanhoBytes * 8) - 1);

        checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
        if (checar != 4 && k >= 7) {
          quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
              quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
        } //fim do if

        posicaoFimDeQuadroCopia = posicaoQuadros;
        return quadroControleDeErro;
      case 3:
        // REALIZADO NA CAMADA FISICA APOS ENQUADRAMENTO
        return quadro;
      default:
        return null;
    }// fim do switch/case
  }//fim do metodo camadaEnlaceDadosTransmissoraControledeErroBitParidadePar

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar
  * Funcao: Metodo que implementa o controle de erro por bit de paridade impar.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar(int quadro[]) {
    ArrayList<Integer> posicaoQuadros = new ArrayList<Integer>();
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    int numerosParidade = 0;

    switch (CamadaEnlaceDadosHost1.tipoDeEnquadramento) {
      case 0:
        for (int i = 0; i < quadro.length; i++) {
          for (int j = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; j >= 0; j--) {
            int bitLido = ManipularBits.lerBit(quadro[i], j);
            quadros.add(bitLido);

            if (bitLido == 1) {
              numerosParidade++;
            } // fim do if
            if (j == 0) {
              posicaoQuadros.add(quadros.size());

              if (numerosParidade % 2 == 0) {
                quadros.add(1);
              } else {
                quadros.add(0);
              } // fim do if
              numerosParidade = 0;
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

        posicaoFimDeQuadroCopia = posicaoQuadros;
        return quadroControleDeErro;
      case 1:
        int quantidade = 0;

        for (int i = 0; i < quadro.length; i++) {
          for (int x = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; x >= 0; x--) {
            int bitLido = ManipularBits.lerBit(quadro[i], x);
            quadros.add(bitLido);

            if (bitLido == 1) {
              numerosParidade++;
            } // fim do if
            quantidade++;

            if (quantidade == 40) {
              posicaoQuadros.add(quadros.size());

              if (numerosParidade % 2 == 0) {
                quadros.add(1);
              } else {
                quadros.add(0);
              } // fim do if
              numerosParidade = 0;
              quantidade = 0;
            } else if (i == quadro.length - 1 && x == 0) {
              posicaoQuadros.add(quadros.size());

              if (numerosParidade % 2 == 0) {
                quadros.add(1);
              } else {
                quadros.add(0);
              } // fim do if
              numerosParidade = 0;
              quantidade = 0;
            } //fim do if
          } // fim do for
        } // fim do for

        //! funcao para transformar arraylist em int[]
        quadroControleDeErro = new int[(int) Math.ceil((double) quadros.size() / 32)];

        k = 31;
        j = 0;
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

        tamanho = posicaoQuadros.get(posicaoQuadros.size() - 1) + 1;
        inteiros = tamanho / 32;
        resto = tamanho - (inteiros * 32);
        tamanhoBytes = (int) Math.ceil((double) resto / 8);

        posicoes = new ArrayList<Integer>();
        for (int i = 0; i < inteiros; i++) {
          posicoes.add(31);
        } //fim do for
        posicoes.add((tamanhoBytes * 8) - 1);

        checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
        if (checar != 4 && k >= 7) {
          quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
              quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
        } //fim do if

        posicaoFimDeQuadroCopia = posicaoQuadros;
        return quadroControleDeErro;
      case 2:
        quantidade = 0;
        int y = 0;

        for (int i = 0; i < quadro.length; i++) {
          for (int x = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; x >= 0; x--) {
            int bitLido = ManipularBits.lerBit(quadro[i], x);
            quadros.add(bitLido);
            quantidade++;

            if (bitLido == 1) {
              numerosParidade++;
            } // fim do if

            if (y < posicaoFimDeQuadroCopia.size()) {
              if (quantidade == posicaoFimDeQuadroCopia.get(y)) {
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
        quadroControleDeErro = new int[(int) Math.ceil((double) quadros.size() / 32)];

        k = 31;
        j = 0;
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

        tamanho = posicaoQuadros.get(posicaoQuadros.size() - 1) + 1;
        inteiros = tamanho / 32;
        resto = tamanho - (inteiros * 32);
        tamanhoBytes = (int) Math.ceil((double) resto / 8);

        posicoes = new ArrayList<Integer>();
        for (int i = 0; i < inteiros; i++) {
          posicoes.add(31);
        } //fim do for
        posicoes.add((tamanhoBytes * 8) - 1);

        checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
        if (checar != 4 && k >= 7) {
          quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
              quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
        } //fim do if

        posicaoFimDeQuadroCopia = posicaoQuadros;
        return quadroControleDeErro;
      case 3:
        // REALIZADO NA CAMADA FISICA APOS ENQUADRAMENTO
        return quadro;
      default:
        return null;
    }// fim do switch/case
  }//fim do metodo camadaEnlaceDadosTransmissoraControledeErroBitParidadeImpar

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErroCRC
  * Funcao: Metodo que implementa o controle de erro CRC da camada de enlace de dados transmissora.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosTransmissoraControleDeErroCRC(int quadro[]) {

    ArrayList<Integer> posicaoQuadros = new ArrayList<Integer>();
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    String Polinomio = "100000100110000010001110110110111";
    StringBuilder quadroString = new StringBuilder();
    switch (CamadaEnlaceDadosHost1.tipoDeEnquadramento) {
      case 0:
        for (int i = 0; i < quadro.length; i++) {
          for (int j = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; j >= 0; j--) {
            int bitLido = ManipularBits.lerBit(quadro[i], j);
            quadroString.append(bitLido);


            if (j == 0) { // fim de quadro
              quadroString.append("00000000000000000000000000000000"); //32 zeros
              String resto = encontrarResto(Polinomio, quadroString.toString());
              sobrepor(quadroString, resto);
              adicionarNumeros(quadroString, quadros);
              posicaoQuadros.add(quadros.size());
              quadroString = new StringBuilder();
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

        posicaoFimDeQuadroCopia = posicaoQuadros;
        return quadroControleDeErro;
      case 1:
        int quantidade = 0;

        for (int i = 0; i < quadro.length; i++) {
          for (int x = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; x >= 0; x--) {
            int bitLido = ManipularBits.lerBit(quadro[i], x);
            quadroString.append(bitLido);

            quantidade++;

            if (quantidade == 40) {
              quadroString.append("00000000000000000000000000000000"); //32 zeros
              String resto = encontrarResto(Polinomio, quadroString.toString());
              sobrepor(quadroString, resto);
              adicionarNumeros(quadroString, quadros);
              posicaoQuadros.add(quadros.size());
              quadroString = new StringBuilder();
              quantidade = 0;
            } else if (i == quadro.length - 1 && x == 0) {
              quadroString.append("00000000000000000000000000000000"); //32 zeros
              String resto = encontrarResto(Polinomio, quadroString.toString());
              sobrepor(quadroString, resto);
              adicionarNumeros(quadroString, quadros);
              posicaoQuadros.add(quadros.size());
              quadroString = new StringBuilder();
              quantidade = 0;
            } //fim do if
          } // fim do for
        } // fim do for

        //! funcao para transformar arraylist em int[]
        quadroControleDeErro = new int[(int) Math.ceil((double) quadros.size() / 32)];

        k = 31;
        j = 0;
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

        tamanho = posicaoQuadros.get(posicaoQuadros.size() - 1);
        inteiros = tamanho / 32;
        resto1 = tamanho - (inteiros * 32);
        tamanhoBytes = (int) Math.ceil((double) resto1 / 8);

        posicoes = new ArrayList<Integer>();
        for (int i = 0; i < inteiros; i++) {
          posicoes.add(31);
        } //fim do for
        posicoes.add((tamanhoBytes * 8) - 1);

        checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
        if (checar != 4 && k >= 7) {
          quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
              quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
        } //fim do if

        posicaoFimDeQuadroCopia = posicaoQuadros;
        return quadroControleDeErro;
      case 2:

        quantidade = 0;
        int y = 0;

        for (int i = 0; i < quadro.length; i++) {
          for (int x = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; x >= 0; x--) {
            int bitLido = ManipularBits.lerBit(quadro[i], x);
            quadroString.append(bitLido);
            quantidade++;

            if (y < posicaoFimDeQuadroCopia.size()) {
              if (quantidade == posicaoFimDeQuadroCopia.get(y)) {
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
        quadroControleDeErro = new int[(int) Math.ceil((double) quadros.size() / 32)];

        k = 31;
        j = 0;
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

        tamanho = posicaoQuadros.get(posicaoQuadros.size() - 1);
        inteiros = tamanho / 32;
        resto1 = tamanho - (inteiros * 32);
        tamanhoBytes = (int) Math.ceil((double) resto1 / 8);

        posicoes = new ArrayList<Integer>();
        for (int i = 0; i < inteiros; i++) {
          posicoes.add(31);
        } //fim do for
        posicoes.add((tamanhoBytes * 8) - 1);

        checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
        if (checar != 4 && k >= 7) {
          quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
              quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
        } //fim do if

        posicaoFimDeQuadroCopia = posicaoQuadros;
        return quadroControleDeErro;
      case 3:
        // REALIZADO NA CAMADA FISICA APOS ENQUADRAMENTO
        return quadro;
      default:
        return null;
    }// fim do switch/case
  }//fim do metodo camadaEnlaceDadosTransmissoraControledeErroCRC

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErroCodigoDeHamming
  * Funcao: Realiza o controle de erro de Hamming
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public int[] camadaEnlaceDadosTransmissoraControleDeErroCodigoDeHamming(int quadro[]) {
    ArrayList<Integer> posicaoQuadros = new ArrayList<Integer>();
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadrosHamming = new ArrayList<Integer>();
    int posicao = 1;

    switch (CamadaEnlaceDadosHost1.tipoDeEnquadramento) {
      case 0:
        for (int i = 0; i < quadro.length; i++) {
          for (int j = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; j >= 0; j--) {
            int bitLido = ManipularBits.lerBit(quadro[i], j);
            if ((posicao & (posicao - 1)) == 0 && posicao != 0) {
              // O numero e uma potencia de 2
              while ((posicao & (posicao - 1)) == 0 && posicao != 0) {
                quadros.add(5);
                posicao++;
              }
              quadros.add(bitLido);
              posicao++;
            } else {
              // O numero nao e uma potencia de 2
              quadros.add(bitLido);
              posicao++;
            } //fim do if

            if (j == 0) {

              ArrayList<ArrayList<Integer>> resultadoK = calcularPotencias(quadros);
              ArrayList<ArrayList<Integer>> posicoesParidade = criarArrayListDePosicoes(resultadoK);

              atualizarArrayList(posicoesParidade, quadros);

              quadrosHamming.addAll(quadros);
              posicaoQuadros.add(quadrosHamming.size());
              posicao = 1;
              quadros.clear();
            } // fim do if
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

        CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia = posicaoQuadros;
        return quadroControleDeErro;

      case 1:
        int quantidade = 0;

        for (int i = 0; i < quadro.length; i++) {
          for (int x = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; x >= 0; x--) {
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

            if (quantidade == 40) {
              ArrayList<ArrayList<Integer>> resultadoK = calcularPotencias(quadros);
              ArrayList<ArrayList<Integer>> posicoesParidade = criarArrayListDePosicoes(resultadoK);

              atualizarArrayList(posicoesParidade, quadros);

              quadrosHamming.addAll(quadros);
              posicaoQuadros.add(quadrosHamming.size());
              posicao = 1;
              quadros.clear();
              quantidade = 0;
            } else if (i == quadro.length - 1 && x == 0) {
              ArrayList<ArrayList<Integer>> resultadoK = calcularPotencias(quadros);
              ArrayList<ArrayList<Integer>> posicoesParidade = criarArrayListDePosicoes(resultadoK);

              atualizarArrayList(posicoesParidade, quadros);

              quadrosHamming.addAll(quadros);
              posicaoQuadros.add(quadrosHamming.size());
              posicao = 1;
              quadros.clear();
              quantidade = 0;
            } //fim do if
          } // fim do for
        } // fim do for

        //! funcao para transformar arraylist em int[]
        quadroControleDeErro = new int[(int) Math.ceil((double) quadrosHamming.size() / 32)];

        k = 31;
        j = 0;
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

        tamanho = posicaoQuadros.get(posicaoQuadros.size() - 1) + 1;
        inteiros = tamanho / 32;
        resto1 = tamanho - (inteiros * 32);
        tamanhoBytes = (int) Math.ceil((double) resto1 / 8);

        posicoes = new ArrayList<Integer>();
        for (int i = 0; i < inteiros; i++) {
          posicoes.add(31);
        } //fim do for
        posicoes.add((tamanhoBytes * 8) - 1);

        checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
        if (checar != 4 && k >= 7) {
          quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
              quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
        } //fim do if

        CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia = posicaoQuadros;
        return quadroControleDeErro;
      case 2:
        quantidade = 0;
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
              } //fim do while
              quadros.add(bitLido);
              posicao++;
            } else {
              // O numero nao e uma potencia de 2
              quadros.add(bitLido);
              posicao++;
            } //fim do if
            quantidade++;

            if (y < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size()) {
              if (quantidade == CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(y)) {
                ArrayList<ArrayList<Integer>> resultadoK = calcularPotencias(quadros);
                ArrayList<ArrayList<Integer>> posicoesParidade =
                    criarArrayListDePosicoes(resultadoK);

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
        quadroControleDeErro = new int[(int) Math.ceil((double) quadrosHamming.size() / 32)];

        k = 31;
        j = 0;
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

        tamanho = posicaoQuadros.get(posicaoQuadros.size() - 1) + 1;
        inteiros = tamanho / 32;
        resto1 = tamanho - (inteiros * 32);
        tamanhoBytes = (int) Math.ceil((double) resto1 / 8);

        posicoes = new ArrayList<Integer>();
        for (int i = 0; i < inteiros; i++) {
          posicoes.add(31);
        } //fim do for
        posicoes.add((tamanhoBytes * 8) - 1);

        checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
        if (checar != 4 && k >= 7) {
          quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
              quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
        } //fim do if

        CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia = posicaoQuadros;
        return quadroControleDeErro;
      case 3:
        // REALIZADO NA CAMADA FISICA APOS ENQUADRAMENTO
        return quadro;
      default:
        return null;
    }// fim do switch/case
  }//fim do metodo camadaEnlaceDadosTransmissoraControleDeErroCodigoDehamming

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeFluxo
  * Funcao: Metodo que implementa o controle de fluxo da camada de enlace de dados transmissora.
  * Parametros: int quadro[]
  * Retorno: int[]
  *************************************************************** */
  public void camadaEnlaceDadosTransmissoraControleDeFluxo(int quadro[]) {
    switch (CamadaEnlaceDadosHost1.tipoDeJanelaDeslizante) {
      case 0: //protocolo de janela deslizante de 1 bit
        camadaEnlaceDadosTransmissoraJanelaDeslizanteUmBit(quadro);
        break;
      case 1: //protocolo de janela deslizante go-back-n
        camadaEnlaceDadosTransmissoraJanelaDeslizanteGoBackN(quadro);
        break;
      case 2: //protocolo de janela deslizante com retransmissão seletiva
        camadaEnlaceDadosTransmissoraJanelaDeslizanteComRetransmissaoSeletiva(quadro);
        //codigo
        break;
    }//fim do switch/case
  }// fim do metodo camadaEnlaceDadosTransmissoraControleDeFluxo

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraJanelaComRetransmissaoSeletiva
  * Funcao: Metodo que implementa o protocolo de janela deslizante com retransmissao seletiva
  * Parametros: int quadro[]
  * Retorno: void
  *************************************************************** */
  private void camadaEnlaceDadosTransmissoraJanelaDeslizanteComRetransmissaoSeletiva(int[] quadro) {
    while (true) {
      if (JanelaDeslizanteRetransmissaoSeletiva.podeEnviar()) {
        MeioDeComunicacao.controleDoMeio.acquireUninterruptibly();
        break;
      } else {
        try {
          Thread.sleep(1000);
        } catch (InterruptedException e) {
        } //fim do try/catch
      } //fim do if
    } //fim do while

    double n = Math.log(posicaoFimDeQuadroCopia.size() + 1) / Math.log(2);
    tamanhoDaSequencia = (int) Math.ceil(n);

    posicaoFimDeQuadroFluxo = new ArrayList<Integer>();

    numAntes = JanelaDeslizanteRetransmissaoSeletiva.getProximoNumeroDeSequencia();
    num = JanelaDeslizanteRetransmissaoSeletiva.getProximoNumeroDeSequencia();

    ArrayList<Integer> quadroControleDeFluxo =
        pegarQuadro(quadro, numAntes, num, posicaoFimDeQuadroCopia);

    int[] resultado;

    ArrayList<Integer> bitList =
        intParaArrayListDeBits(JanelaDeslizanteRetransmissaoSeletiva.getProximoNumeroDeSequencia());

    for (int i = 0; i < tamanhoDaSequencia - bitList.size(); i++) {
      quadroControleDeFluxo.add(0);
    }
    quadroControleDeFluxo.addAll(bitList);

    if (!buffer.containsKey(JanelaDeslizanteRetransmissaoSeletiva.getProximoNumeroDeSequencia())) {
      resultado = new int[(int) Math.ceil((double) quadroControleDeFluxo.size() / 32)];

      int k = 31;
      int j = 0;
      for (int i = 0; i < quadroControleDeFluxo.size(); i++) {
        if (k == -1) {
          k = 31;
          j++;
        } // fim do if

        if (quadroControleDeFluxo.get(i) == 1) {
          resultado[j] = ManipularBits.adicionarBit1(resultado[j], k);
        } else {
          resultado[j] = ManipularBits.adicionarBit0(resultado[j], k);
        } // fim do if
        k--;
      } // fim do for

      int tamanho = quadroControleDeFluxo.size();

      int inteiros = tamanho / 32;
      int resto = tamanho - (inteiros * 32);
      int tamanhoBytes = (int) Math.ceil((double) resto / 8);

      ArrayList<Integer> posicoes = new ArrayList<Integer>();
      for (int i = 0; i < inteiros; i++) {
        posicoes.add(31);
      } // fim do for
      posicoes.add((tamanhoBytes * 8) - 1);

      int checar = (posicoes.get(resultado.length - 1) + 1) / 8;
      if (checar != 4 && k >= 7) {
        resultado[resultado.length - 1] =
            ManipularBits.deslocarParaDireita(resultado[resultado.length - 1], 32 - checar * 8);
      } // fim do if

      buffer.put(JanelaDeslizanteRetransmissaoSeletiva.getProximoNumeroDeSequencia(), resultado);
    } else {
      resultado = buffer.get(JanelaDeslizanteRetransmissaoSeletiva.getProximoNumeroDeSequencia());
    } // fim do if

    int numeroDeSeq = JanelaDeslizanteRetransmissaoSeletiva.getProximoNumeroDeSequencia();

    while (true) {
      if (JanelaDeslizanteRetransmissaoSeletiva.podeEnviar()) {
        JanelaDeslizanteRetransmissaoSeletiva.enviarPacote();
        if (!JanelaDeslizanteRetransmissaoSeletiva.podeEnviar()) {
          ackChecando = false;
        } // fim do if
        break;
      } else {
        try {
          Thread.sleep(1000);
        } catch (InterruptedException e) {
        } // fim do try/catch
      } // fim do if 
    } // fim do while

    posicaoFimDeQuadro = new ArrayList<Integer>();

    if (tipoDeControleDeErro == 2 || tipoDeControleDeErro == 3) {
      for (int i = 0; i < (num + 1) - numAntes; i++) {
        if (numAntes - 1 >= 0) {
          posicaoFimDeQuadro.add((posicaoFimDeQuadroCopia.get(numAntes + i))
              - (posicaoFimDeQuadroCopia.get(numAntes - 1)));
        } else {
          posicaoFimDeQuadro.add(posicaoFimDeQuadroCopia.get(numAntes + i));
        } // fim do if
      } // fim do for
    } else {
      for (int i = 0; i < (num + 1) - numAntes; i++) {
        if (numAntes - 1 >= 0) {
          posicaoFimDeQuadro.add((posicaoFimDeQuadroCopia.get(numAntes + i))
              - (posicaoFimDeQuadroCopia.get(numAntes - 1) + 1));
        } else {
          posicaoFimDeQuadro.add(posicaoFimDeQuadroCopia.get(numAntes + i));
        } // fim do if
      } // fim do for
    } // fim do if

    posicaoFimDeQuadroFluxo.add(quadroControleDeFluxo.size());

    if (cft == null) {
      cft = new CamadaFisicaHost1();
    } // fim do if

    threadChecar = true;

    Temporizador temporizador = new Temporizador(Integer.toString(numeroDeSeq), 30);
    Platform.runLater(() -> {
      temporizadores.add(temporizador);
      temporizadorMap.put(Integer.toString(numeroDeSeq), temporizador);
      temporizador.start();
      JanelaDeslizanteRetransmissaoSeletiva.timerRodando++;
    }); // fim do runLater

    threadAtual = new Thread(() -> {
      try {
        // Espera pela conclusão do CompletableFuture
        Temporizador.Estado estado = temporizador.getConclusaoFutura().get();

        // Realiza ações adicionais com base na conclusão do temporizador

        if (estado == Temporizador.Estado.EXPIRADO
            || estado == Temporizador.Estado.CONFIRMACAO_NEGATIVA) {

          CamadaEnlaceDadosHost1.ackChecando = true;
          JanelaDeslizanteRetransmissaoSeletiva.receberNack(numeroDeSeq);
          JanelaDeslizanteRetransmissaoSeletiva.timerRodando--;

        } else if (estado == Temporizador.Estado.CONFIRMACAO_POSITIVA) {
          buffer.remove(numeroDeSeq);
          JanelaDeslizanteRetransmissaoSeletiva.receberAck(numeroDeSeq);
          JanelaDeslizanteRetransmissaoSeletiva.timerRodando--;
        }
      } catch (InterruptedException | ExecutionException e) {
        Thread.currentThread().interrupt(); // Restaura a flag de interrupção
      } // fim do try/catch
    }); // fim do thread
    threadAtual.start();

    CamadaEnlaceDadosHost1.cft.camadaFisicaTransmissora(resultado);

    while (true) {
      if (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
          .size() == CamadaEnlaceDadosHost2.pacotesRecebidos.size()) {
        if (JanelaDeslizanteRetransmissaoSeletiva.contarAck != CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
            .size()) {
          Temporizador ultimoTimer = null;
          boolean gerarBreak = true;
          for (Map.Entry<String, Temporizador> entry : temporizadorMap.entrySet()) {
            if (gerarBreak) {
              ultimoTimer = entry.getValue();

              if (ultimoTimer.getEstado() == "RODANDO") {
                gerarBreak = false;
              } // fim do if
            } // fim do if
          } // fim do for


          if (ultimoTimer.getEstado() == "RODANDO") {
            while (true) {
              if (ultimoTimer.getEstado() != "RODANDO") {
                break;
              } else {
                try {
                  Thread.sleep(500);
                } catch (InterruptedException e) {
                } // fim do try/catch
              } // fim do if
            } // fim do while
          } // fim do if

          if (ultimoTimer.getEstado() == "CONFIRMACAO_POSITIVA") {
            if (JanelaDeslizanteRetransmissaoSeletiva.contarAck == CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
                .size()) {
              break;
            } // fim do if

          } else if (ultimoTimer.getEstado() == "EXPIRADO"
              || ultimoTimer.getEstado() == "CONFIRMACAO_NEGATIVA") {
          } // fim do if

        } else {
          break;
        } // fim do if
      } // fim do if

      if (JanelaDeslizanteRetransmissaoSeletiva
          .getProximoNumeroDeSequencia() < posicaoFimDeQuadroCopia.size()) {
        camadaEnlaceDadosTransmissoraControleDeFluxo(quadro);
        break;
      } else {
        try {
          Thread.sleep(1000);
        } catch (InterruptedException e) {
        } // fim do try/catch
      } // fim do if
    } // fim do while
  } // fim do metodo camadaEnlaceDadosTransmissoraJanelaDeslizanteComRetransmissaoSeletiva

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraJanelaDeslizanteGoBackN
  * Funcao: Metodo que implementa o protocolo de janela deslizante go-back-n
  * Parametros: int quadro[]
  * Retorno: void
  *************************************************************** */
  private void camadaEnlaceDadosTransmissoraJanelaDeslizanteGoBackN(int[] quadro) {

    while (true) {
      if (JanelaDeslizanteGoBackN.podeEnviar()) {
        MeioDeComunicacao.controleDoMeio.acquireUninterruptibly();
        break;
      } else {
        try {
          Thread.sleep(1000);
        } catch (InterruptedException e) {
        } //fim do try/catch
      } //fim do if
    } //fim do while

    double n = Math.log(posicaoFimDeQuadroCopia.size() + 1) / Math.log(2);
    tamanhoDaSequencia = (int) Math.ceil(n);

    posicaoFimDeQuadroFluxo = new ArrayList<Integer>();

    numAntes = JanelaDeslizanteGoBackN.getProximoNumeroDeSequencia();
    num = JanelaDeslizanteGoBackN.getProximoNumeroDeSequencia();

    ArrayList<Integer> quadroControleDeFluxo =
        pegarQuadro(quadro, numAntes, num, posicaoFimDeQuadroCopia);

    int[] resultado;

    ArrayList<Integer> bitList =
        intParaArrayListDeBits(JanelaDeslizanteGoBackN.getProximoNumeroDeSequencia());

    for (int i = 0; i < tamanhoDaSequencia - bitList.size(); i++) {
      quadroControleDeFluxo.add(0);
    } //fim do for
    quadroControleDeFluxo.addAll(bitList);

    if (!buffer.containsKey(JanelaDeslizanteGoBackN.getProximoNumeroDeSequencia())) {
      resultado = new int[(int) Math.ceil((double) quadroControleDeFluxo.size() / 32)];

      int k = 31;
      int j = 0;
      for (int i = 0; i < quadroControleDeFluxo.size(); i++) {
        if (k == -1) {
          k = 31;
          j++;
        } //fim do if

        if (quadroControleDeFluxo.get(i) == 1) {
          resultado[j] = ManipularBits.adicionarBit1(resultado[j], k);
        } else {
          resultado[j] = ManipularBits.adicionarBit0(resultado[j], k);
        } //fim do if
        k--;
      } // fim do for

      int tamanho = quadroControleDeFluxo.size();
      int inteiros = tamanho / 32;
      int resto = tamanho - (inteiros * 32);
      int tamanhoBytes = (int) Math.ceil((double) resto / 8);

      ArrayList<Integer> posicoes = new ArrayList<Integer>();
      for (int i = 0; i < inteiros; i++) {
        posicoes.add(31);
      } //fim do for
      posicoes.add((tamanhoBytes * 8) - 1);

      int checar = (posicoes.get(resultado.length - 1) + 1) / 8;
      if (checar != 4 && k >= 7) {
        resultado[resultado.length - 1] =
            ManipularBits.deslocarParaDireita(resultado[resultado.length - 1], 32 - checar * 8);
      } //fim do if

      buffer.put(JanelaDeslizanteGoBackN.getProximoNumeroDeSequencia(), resultado);

    } else {
      resultado = buffer.get(JanelaDeslizanteGoBackN.getProximoNumeroDeSequencia());
    } //fim do if

    int numeroDeSeq = JanelaDeslizanteGoBackN.getProximoNumeroDeSequencia();

    while (true) {
      if (JanelaDeslizanteGoBackN.podeEnviar()) {
        JanelaDeslizanteGoBackN.enviarPacote();
        if (!JanelaDeslizanteGoBackN.podeEnviar()) {
          ackChecando = false;
        } //fim do if
        break;
      } else {
        try {
          Thread.sleep(1000);
        } catch (InterruptedException e) {
        } //fim do try/catch
      } //fim do if
    } //fim do while

    posicaoFimDeQuadro = new ArrayList<Integer>();

    if (tipoDeControleDeErro == 2 || tipoDeControleDeErro == 3) {
      for (int i = 0; i < (num + 1) - numAntes; i++) {
        if (numAntes - 1 >= 0) {
          posicaoFimDeQuadro.add((posicaoFimDeQuadroCopia.get(numAntes + i))
              - (posicaoFimDeQuadroCopia.get(numAntes - 1)));
        } else {
          posicaoFimDeQuadro.add(posicaoFimDeQuadroCopia.get(numAntes + i));
        } //fim do if
      } //fim do for
    } else {
      for (int i = 0; i < (num + 1) - numAntes; i++) {
        if (numAntes - 1 >= 0) {
          posicaoFimDeQuadro.add((posicaoFimDeQuadroCopia.get(numAntes + i))
              - (posicaoFimDeQuadroCopia.get(numAntes - 1) + 1));
        } else {
          posicaoFimDeQuadro.add(posicaoFimDeQuadroCopia.get(numAntes + i));
        } //fim do if
      } //fim do for
    } //fim do if

    posicaoFimDeQuadroFluxo.add(quadroControleDeFluxo.size());

    if (cft == null) {
      cft = new CamadaFisicaHost1();
    } //fim do if

    threadChecar = true;

    Temporizador temporizador = new Temporizador(Integer.toString(numeroDeSeq), 30);
    Platform.runLater(() -> {
      temporizadores.add(temporizador);
      temporizadorMap.put(Integer.toString(numeroDeSeq), temporizador);
      temporizador.start();
      JanelaDeslizanteGoBackN.timerRodando++;
    }); //fim do runLater

    threadAtual = new Thread(() -> {
      try {
        // Espera pela conclusão do CompletableFuture
        Temporizador.Estado estado = temporizador.getConclusaoFutura().get();
        // Realiza ações adicionais com base na conclusão do temporizador

        if (estado == Temporizador.Estado.EXPIRADO
            || estado == Temporizador.Estado.CONFIRMACAO_NEGATIVA) {

          CamadaEnlaceDadosHost1.ackChecando = true;

          if (num >= numeroDeSeq) {
            if (temporizadorMap.get(String.valueOf(numeroDeSeq)).getEstado() != "RODANDO") {
              JanelaDeslizanteGoBackN.proximoNumeroDeSequencia = numeroDeSeq;
            } //fim do if
          } //fim do if

          JanelaDeslizanteGoBackN.timerRodando--;

        } else if (estado == Temporizador.Estado.CONFIRMACAO_POSITIVA) {
          buffer.remove(numeroDeSeq);
          JanelaDeslizanteGoBackN.receberAck(numeroDeSeq);
          JanelaDeslizanteGoBackN.timerRodando--;
        } //fim do if
      } catch (InterruptedException | ExecutionException e) {
        Thread.currentThread().interrupt(); // Restaura a flag de interrupção
      } //fim do try/catch
    }); //fim do thread
    threadAtual.start();


    CamadaEnlaceDadosHost1.cft.camadaFisicaTransmissora(resultado);

    while (true) {

      if (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
          .size() == CamadaEnlaceDadosHost2.pacotesRecebidos.size()) {
        if (JanelaDeslizanteGoBackN.contarAck != CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
            .size()) {
          Temporizador ultimoTimer = null;
          boolean gerarBreak = true;
          for (Map.Entry<String, Temporizador> entry : temporizadorMap.entrySet()) {
            if (gerarBreak) {
              ultimoTimer = entry.getValue();

              if (ultimoTimer.getEstado() == "RODANDO") {
                gerarBreak = false;
              } //fim do if
            } //fim do if
          } //fim do for


          if (ultimoTimer.getEstado() == "RODANDO") {
            while (true) {
              if (ultimoTimer.getEstado() != "RODANDO") {
                break;
              } else {
                try {
                  Thread.sleep(500);
                } catch (InterruptedException e) {

                } //fim do try/catch
              } //fim do if
            } //fim do while
          } //fim do if

          if (ultimoTimer.getEstado() == "CONFIRMACAO_POSITIVA") {
            if (JanelaDeslizanteGoBackN.contarAck == CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
                .size()) {

              break;
            } //fim do if

          } else if (ultimoTimer.getEstado() == "EXPIRADO"
              || ultimoTimer.getEstado() == "CONFIRMACAO_NEGATIVA") {

          } //fim do if

        } else {
          break;
        } //fim do if
      } //fim do if


      if (JanelaDeslizanteGoBackN.getProximoNumeroDeSequencia() < posicaoFimDeQuadroCopia.size()) {
        camadaEnlaceDadosTransmissoraControleDeFluxo(quadro);
        break;
      } else {

        try {
          Thread.sleep(1000);
        } catch (InterruptedException e) {

        } //fim do try/catch
      } //fim do if
    } //fim do while
  } //fim do metodo camadaEnlaceDadosTransmissoraJanelaDeslizanteGoBackN

  /* ***************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraJanelaDeslizanteUmBit
  * Funcao: Metodo que implementa o protocolo de janela deslizante de 1 bit
  * Parametros: int quadro[]
  * Retorno: void
  *************************************************************** */
  private void camadaEnlaceDadosTransmissoraJanelaDeslizanteUmBit(int[] quadro) {
    tamanhoDaSequencia = 1;
    if (threadAtual != null && threadAtual.isAlive()) {
      threadChecar = false;

      threadAtual.interrupt(); // Interrompe a thread atual
    } //fim do if

    posicaoFimDeQuadroFluxo = new ArrayList<Integer>();

    ArrayList<Integer> quadroControleDeFluxo =
        pegarQuadro(quadro, numAntes, num, posicaoFimDeQuadroCopia);
    quadroControleDeFluxo.add(JanelaDeslizante1Bit.getProximoNumeroDeSequencia());
    int numeroDeSeq = JanelaDeslizante1Bit.getProximoNumeroDeSequencia();


    int[] resultado = new int[(int) Math.ceil((double) quadroControleDeFluxo.size() / 32)];

    int k = 31;
    int j = 0;
    for (int i = 0; i < quadroControleDeFluxo.size(); i++) {
      if (k == -1) {
        k = 31;
        j++;
      } // fim do if

      if (quadroControleDeFluxo.get(i) == 1) {
        resultado[j] = ManipularBits.adicionarBit1(resultado[j], k);
      } else {
        resultado[j] = ManipularBits.adicionarBit0(resultado[j], k);
      } // fim do if
      k--;
    } // fim do for

    int tamanho = quadroControleDeFluxo.size();
    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } // fim do for
    posicoes.add((tamanhoBytes * 8) - 1);


    int checar = (posicoes.get(resultado.length - 1) + 1) / 8;
    if (checar != 4 && k >= 7) {
      resultado[resultado.length - 1] =
          ManipularBits.deslocarParaDireita(resultado[resultado.length - 1], 32 - checar * 8);
    } // fim do if

    buffer.put(JanelaDeslizante1Bit.getProximoNumeroDeSequencia(), resultado);

    JanelaDeslizante1Bit.enviarPacote();

    posicaoFimDeQuadro = new ArrayList<Integer>();

    if (tipoDeControleDeErro == 2 || tipoDeControleDeErro == 3) {
      for (int i = 0; i < (num + 1) - numAntes; i++) {
        if (numAntes - 1 >= 0) {
          posicaoFimDeQuadro.add((posicaoFimDeQuadroCopia.get(numAntes + i))
              - (posicaoFimDeQuadroCopia.get(numAntes - 1)));
        } else {
          posicaoFimDeQuadro.add(posicaoFimDeQuadroCopia.get(numAntes + i));
        } // fim do if
      } // fim do for
    } else {
      for (int i = 0; i < (num + 1) - numAntes; i++) {
        if (numAntes - 1 >= 0) {
          posicaoFimDeQuadro.add((posicaoFimDeQuadroCopia.get(numAntes + i))
              - (posicaoFimDeQuadroCopia.get(numAntes - 1) + 1));
        } else {
          posicaoFimDeQuadro.add(posicaoFimDeQuadroCopia.get(numAntes + i));
        } // fim do if
      } // fim do for
    } // fim do if

    posicaoFimDeQuadroFluxo.add(quadroControleDeFluxo.size());

    if (cft == null) {
      cft = new CamadaFisicaHost1();
    } // fim do if

    threadChecar = true;

    Temporizador temporizador = new Temporizador(Integer.toString(numeroDeSeq), 10);
    Platform.runLater(() -> {
      temporizadores.add(temporizador);
      temporizadorMap.put(Integer.toString(numeroDeSeq), temporizador);
      temporizador.start();
    }); // fim do runLater

    threadAtual = new Thread(() -> {
      try {
        // Espera pela conclusão do CompletableFuture
        Temporizador.Estado estado = temporizador.getConclusaoFutura().get();

        // Realiza ações adicionais com base na conclusão do temporizador

        if (estado == Temporizador.Estado.EXPIRADO
            || estado == Temporizador.Estado.CONFIRMACAO_NEGATIVA) {

          while (threadChecar) {
            Temporizador novoTimer = new Temporizador(Integer.toString(numeroDeSeq), 10);
            Platform.runLater(() -> {
              temporizadores.add(novoTimer);
              temporizadorMap.put(Integer.toString(numeroDeSeq), novoTimer);
              novoTimer.start();
            }); // fim do runLater

            Thread newThread = new Thread(() -> {
              try {
                Temporizador.Estado novoEstado = novoTimer.getConclusaoFutura().get();

                if (novoEstado == Temporizador.Estado.EXPIRADO
                    || novoEstado == Temporizador.Estado.CONFIRMACAO_NEGATIVA) {
                } else if (novoEstado == Temporizador.Estado.CONFIRMACAO_POSITIVA) {
                  buffer.remove(numeroDeSeq);
                  JanelaDeslizante1Bit.receberAck(numeroDeSeq);

                  if (num < posicaoFimDeQuadroCopia.size() - 1) {
                    num++;
                    numAntes++;
                    threadChecar = false;
                    camadaEnlaceDadosTransmissoraControleDeFluxo(quadro);
                  } else {
                    threadChecar = false; // ?
                  } // fim do if
                } // fim do if
              } catch (InterruptedException | ExecutionException e) {
                Thread.currentThread().interrupt(); // Restaura a flag de interrupção
              } // fim do try/catch
            }); // fim do thread
            newThread.start();

            CamadaEnlaceDadosHost1.cft.camadaFisicaTransmissora(resultado);

            try {
              newThread.join();
            } catch (InterruptedException e) {
              Thread.currentThread().interrupt(); // Restaura a flag de interrupção
            } // fim do try/catch
          } // fim do while
        } else if (estado == Temporizador.Estado.CONFIRMACAO_POSITIVA) {

          buffer.remove(numeroDeSeq);
          JanelaDeslizante1Bit.receberAck(numeroDeSeq);

          if (num < posicaoFimDeQuadroCopia.size() - 1) {
            num++;
            numAntes++;
            camadaEnlaceDadosTransmissoraControleDeFluxo(quadro);
          } else {
          } // fim do if
        } // fim do if
      } catch (InterruptedException | ExecutionException e) {
        Thread.currentThread().interrupt(); // Restaura a flag de interrupção
      } // fim do try/catch
    }); // fim da threadAtual
    threadAtual.start();

    CamadaEnlaceDadosHost1.cft.camadaFisicaTransmissora(resultado);
  } // fim do metodo camadaEnlaceDadosTransmissoraJanelaDeslizanteUmBit

  /* ***************************************************************
  * Metodo: confirmarPositivo
  * Funcao: Metodo que confirma a recepcao positiva de um pacote
  * Parametros: String id
  * Retorno: void
  *************************************************************** */
  public static void confirmarPositivo(String id) {
    Temporizador temporizador = temporizadorMap.get(id);
    if (temporizador != null) {
      temporizador.confirmarPositivo();
    } // fim do if
  } // fim do metodo confirmarPositivo

  /* ***************************************************************
  * Metodo: confirmarNegativo
  * Funcao: Metodo que confirma a recepcao negativa de um pacote
  * Parametros: String id
  * Retorno: void
  *************************************************************** */
  public static void confirmarNegativo(String id) {
    Temporizador temporizador = temporizadorMap.get(id);
    if (temporizador != null) {
      temporizador.confirmarNegativo();
    } // fim do if
  } // fim do metodo confirmarNegativo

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
      } // fim do if
    } // fim do for

    // Criar um novo array com tamanho igual ao numero de elementos nao vazios
    int[] novoArray = new int[contador];

    // Copiar os elementos nao vazios para o novo array
    int indice = 0;
    for (int i = 0; i < array.length; i++) {
      if (array[i] != 0) {
        novoArray[indice++] = array[i];
      } // fim do if
    } // fim do for
    return novoArray;
  }// fim do metodo removerElementosVazios

  /* ***************************************************************
  * Metodo: encontrarResto
  * Funcao: Metodo que encontra o resto da divisao entre dois numeros binarios.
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
  * Funcao: Metodo que adiciona zeros a esquerda para igualar o comprimento das strings.
  * Parametros: String str, int tamanho, char caracter
  * Retorno: String
  *************************************************************** */
  public static String leftPad(String str, int tamanho, char caracter) {
    StringBuilder padString = new StringBuilder(str);
    while (padString.length() < tamanho) {
      padString.insert(0, caracter);
    } //fim do while
    return padString.toString();
  }//fim do metodo leftPad

  /* ***************************************************************
  * Metodo: sobrepor
  * Funcao: Metodo que sobrepoe uma string em outra.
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
  * Funcao: Metodo que adiciona os numeros de uma string em um ArrayList.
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
  * Funcao: Metodo que calcula as potencias de 2 de um numero.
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
  * Funcao: Metodo que cria um ArrayList de posicoes.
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
  * Funcao: Metodo que calcula o valor de r.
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
  * Funcao: Metodo que atualiza o ArrayList de acordo com o numero de uns.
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
  * Funcao: Metodo que verifica se o bit de paridade inserido esta correto.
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
  * Metodo: pegarQuadro
  * Funcao: Metodo que pega o quadro de acordo com as posicoes.
  * Parametros: int[] quadro, int numAntes, int num, ArrayList<Integer> posicoesArray
  * Retorno: ArrayList<Integer>
  *************************************************************** */
  public static ArrayList<Integer> pegarQuadro(int[] quadro, int numAntes, int num,
      ArrayList<Integer> posicoesArray) {

    int tamanho = 0;
    if (tipoDeControleDeErro == 2) {
      tamanho = posicoesArray.get(posicoesArray.size() - 1);
    } else {
      tamanho = posicoesArray.get(posicoesArray.size() - 1) + 1;
    } //fim do if
    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } //fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

    ArrayList<Integer> quadros = new ArrayList<>();

    for (int i = 0; i < quadro.length; i++) {
      for (int j = posicoes.get(i); j >= 0; j--) {
        int bitLido = ManipularBits.lerBit(quadro[i], j);
        quadros.add(bitLido);
      } // fim do for
    } // fim do for

    int posicao = posicoesArray.get(num);

    int ultimaPosicao = 0;

    if (numAntes - 1 >= 0) {
      if (tipoDeControleDeErro == 2 || tipoDeControleDeErro == 3) {
        ultimaPosicao = posicoesArray.get(numAntes - 1); //+ 1;
      } else {
        ultimaPosicao = posicoesArray.get(numAntes - 1) + 1;
      } //fim do if
    } //fim do if


    ArrayList<Integer> subLista = new ArrayList<Integer>();
    if (tipoDeControleDeErro == 2 || tipoDeControleDeErro == 3) {
      subLista = new ArrayList<>(quadros.subList(ultimaPosicao, posicao));
    } else {
      subLista = new ArrayList<>(quadros.subList(ultimaPosicao, posicao + 1)); // posicao+1
    } //fim do if

    return subLista;
  } // fim do metodo pegarQuadro

  /* ***************************************************************
  * Metodo: receberAck
  * Funcao: Metodo que recebe um ack.
  * Parametros: int[] quadro
  * Retorno: void
  *************************************************************** */
  public static void receberAck(int[] quadro) {
    erro = false;

    StringBuilder sb = new StringBuilder();
    sb.append("┏┓        ┓    ┓   ┏┓  ┓      ┳┓\n");
    sb.append("┃ ┏┓┏┳┓┏┓┏┫┏┓ ┏┫┏┓ ┣ ┏┓┃┏┓┏┏┓ ┣┫┏┓┏┏┓┏┓╋┏┓┏┓┏┓\n");
    sb.append("┗┛┗┻┛┗┗┗┻┗┻┗┻ ┗┻┗  ┗┛┛┗┗┗┻┗┗  ┛┗┗ ┗┗ ┣┛┗┗┛┛ ┗┻\n");

    Platform.runLater(() -> {
      Principal.areaDeTextoHost1.appendText("\n\n" + sb.toString());
    }); // fim do runLater

    int[] quadroErro = null;

    switch (tipoDeControleDeErro) {
      case 0: //bit de paridade par
        quadroErro = camadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n" + "Ack Controle de Erro: Bit de Paridade (Par)" + "\n");
        }); // fim do runLater
        break;
      case 1: //bit de paridade impar
        quadroErro = camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n" + "Ack Controle de Erro: Bit de Paridade (Impar)" + "\n");
        }); // fim do runLater
        break;
      case 2: //CRC
        quadroErro = camadaEnlaceDadosReceptoraControleDeErroCRC(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1.appendText("\n" + "Ack Controle de Erro: CRC" + "\n");
        }); // fim do runLater
        break;
      case 3: //codigo de hamming
        quadroErro = camadaEnlaceDadosReceptoraControleDeErroCodigoDeHamming(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n" + "Ack Controle de Erro: Codigo de Hamming" + "\n");
        }); // fim do runLater
        break;
    }//fim do switch/case

    for (int i = 0; i < quadroErro.length; i++) {
      int num = quadroErro[i];
      int posicao = i;
      try {
        Thread.sleep(20);
      } catch (InterruptedException e) {

      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoHost1.appendText("\n" + "Ack sem o Controle de Erro" + "[" + posicao
            + "]" + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    if (tipoDeJanelaDeslizante == 0) {
      if (erro == false) {
        if (AnimacaoFluxoDeBits.ocorreuErro == true) {
          Platform.runLater(() -> {
            Principal.areaDeTextoHost1
                .appendText("\n\n" + "O ack recebido possui erro e nao foi detectado.");
          }); // fim do runLater
        } else {
          Platform.runLater(() -> {
            Principal.areaDeTextoHost1.appendText("\n\n" + "O ack recebido nao possui erro.");
          }); // fim do runLater
        } // fim do if

        int seq = ManipularBits.lerBit(quadro[0], 7);

        if (JanelaDeslizante1Bit.receberAckChecar(seq) == true) {

          confirmarPositivo(Integer.toString(seq));

          if (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
              .size() == CamadaEnlaceDadosHost2.pacotesRecebidos.size()) {
            CamadaEnlaceDadosHost2.fim.release();
          } // fim do if
        } else {

        } // fim do if
      } else {
        if (AnimacaoFluxoDeBits.ocorreuErro == true) {

          Platform.runLater(() -> {
            Principal.areaDeTextoHost1
                .appendText("\n\n" + "O ack recebido possui erro e foi detectado.");
          }); // fim do runLater
        } // fim do if
      } // fim do if
    } else if (tipoDeJanelaDeslizante == 1) {
      if (erro == false) {
        if (AnimacaoFluxoDeBits.ocorreuErro == true) {

          Platform.runLater(() -> {
            Principal.areaDeTextoHost1
                .appendText("\n\n" + "O ack recebido possui erro e nao foi detectado.");
          }); // fim do runLater
        } else {
          Platform.runLater(() -> {
            Principal.areaDeTextoHost1.appendText("\n\n" + "O ack recebido nao possui erro.");
          }); // fim do runLater
        } // fim do if

        ArrayList<Integer> seqBinario = new ArrayList<Integer>();

        int tamanho = tamanhoDaSequencia;
        int inteiros = tamanho / 32;
        int resto = tamanho - (inteiros * 32);
        int tamanhoBytes = (int) Math.ceil((double) resto / 8);

        ArrayList<Integer> posicoes = new ArrayList<Integer>();
        for (int i = 0; i < inteiros; i++) {
          posicoes.add(31);
        } // fim do for
        posicoes.add((tamanhoBytes * 8) - 1);



        for (int i = 0; i < quadroErro.length; i++) { // quadro
          for (int j = posicoes.get(i); j >= 0; j--) {
            int bitLido = ManipularBits.lerBit(quadroErro[i], j); // quadro
            seqBinario.add(bitLido);
          } // fim do for
        } // fim do for

        while (seqBinario.size() != tamanho) {
          seqBinario.remove(seqBinario.size() - 1);
        } // fim do while

        int seq = CamadaEnlaceDadosHost2.arrayListDeBitsParaInt(seqBinario);

        if (JanelaDeslizanteGoBackN.receberAckCheck(seq) == true) {

          CamadaEnlaceDadosHost1.ackChecando = true;
          confirmarPositivo(Integer.toString(seq));

          if (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
              .size() == CamadaEnlaceDadosHost2.pacotesRecebidos.size()
              && JanelaDeslizanteGoBackN.contarAck == CamadaEnlaceDadosHost2.pacotesRecebidos
                  .size()) {

            CamadaEnlaceDadosHost2.fim.release();
          } else {
          } // fim do if
        } else {
        } // fim do if
      } else {
        if (AnimacaoFluxoDeBits.ocorreuErro == true) {

          Platform.runLater(() -> {
            Principal.areaDeTextoHost1
                .appendText("\n\n" + "O ack recebido possui erro e foi detectado.");
          }); // fim do runLater
        } // fim do if
      } // fim do if
    } else if (tipoDeJanelaDeslizante == 2) {
      if (erro == false) {
        if (AnimacaoFluxoDeBits.ocorreuErro == true) {
          Platform.runLater(() -> {
            Principal.areaDeTextoHost1
                .appendText("\n\n" + "O ack recebido possui erro e nao foi detectado.");
          }); // fim do runLater
        } else {
          Platform.runLater(() -> {
            Principal.areaDeTextoHost1.appendText("\n\n" + "O ack recebido nao possui erro.");
          }); // fim do runLater
        } // fim do if

        ArrayList<Integer> seqBinario = new ArrayList<Integer>();

        int tamanho = tamanhoDaSequencia + 1;
        int inteiros = tamanho / 32;
        int resto = tamanho - (inteiros * 32);
        int tamanhoBytes = (int) Math.ceil((double) resto / 8);

        ArrayList<Integer> posicoes = new ArrayList<Integer>();
        for (int i = 0; i < inteiros; i++) {
          posicoes.add(31);
        } // fim do for
        posicoes.add((tamanhoBytes * 8) - 1);

        for (int i = 0; i < quadroErro.length; i++) { // quadro
          for (int j = posicoes.get(i); j >= 0; j--) {
            int bitLido = ManipularBits.lerBit(quadroErro[i], j); // quadro
            seqBinario.add(bitLido);
          } // fim do for
        } // fim do for

        while (seqBinario.size() != tamanho) {
          seqBinario.remove(seqBinario.size() - 1);
        } // fim do while

        if (seqBinario.get(seqBinario.size() - 1) == 1) {
          seqBinario.remove(seqBinario.size() - 1);
          int seq = CamadaEnlaceDadosHost2.arrayListDeBitsParaInt(seqBinario);
          confirmarNegativo(Integer.toString(seq));
        } else {
          seqBinario.remove(seqBinario.size() - 1);
          
          int seq = CamadaEnlaceDadosHost2.arrayListDeBitsParaInt(seqBinario);

          if (JanelaDeslizanteRetransmissaoSeletiva.receberAckChecar(seq) == true) {

            CamadaEnlaceDadosHost1.ackChecando = true;
            confirmarPositivo(Integer.toString(seq));

            if (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
                .size() == CamadaEnlaceDadosHost2.pacotesRecebidos.size()
                && JanelaDeslizanteRetransmissaoSeletiva.contarAck == CamadaEnlaceDadosHost2.pacotesRecebidos
                    .size()) {

              CamadaEnlaceDadosHost2.fim.release();
            } else {
            } // fim do else
          } else {
          } // fim do else
        } // fim do if
      } else {
        if (AnimacaoFluxoDeBits.ocorreuErro == true) {

          Platform.runLater(() -> {
            Principal.areaDeTextoHost1
                .appendText("\n\n" + "O ack recebido possui erro e foi detectado.");
          }); // fim do runLater
        } // fim do if
      } // fim do if
    } // fim do if
    MeioDeComunicacao.controleDoMeio.release();
  } // fim do metodo receberAck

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

    int tamanho =
        CamadaEnlaceDadosHost2.ackPosicao.get(CamadaEnlaceDadosHost2.ackPosicao.size() - 1) + 1;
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
      if (x < CamadaEnlaceDadosHost2.ackPosicao.size()) {
        if (i <= CamadaEnlaceDadosHost2.ackPosicao.get(x)) {
          if (i != CamadaEnlaceDadosHost2.ackPosicao.get(x)) {
            quadroSemControleDeErro.add(quadros.get(i));
          } else {
          } //fim do if
          if (quadros.get(i) == 1) {
            numerosParidade++;
          } // fim do if

          if (i == CamadaEnlaceDadosHost2.ackPosicao.get(x)) {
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
  public static int[] camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar(int quadro[]) {
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadroSemControleDeErro = new ArrayList<Integer>();
    int numerosParidade = 0;

    int tamanho =
        CamadaEnlaceDadosHost2.ackPosicao.get(CamadaEnlaceDadosHost2.ackPosicao.size() - 1) + 1;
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
      if (x < CamadaEnlaceDadosHost2.ackPosicao.size()) {
        if (i <= CamadaEnlaceDadosHost2.ackPosicao.get(x)) {
          if (i != CamadaEnlaceDadosHost2.ackPosicao.get(x)) {
            quadroSemControleDeErro.add(quadros.get(i));
          } else {
          } //fim do if
          if (quadros.get(i) == 1) {
            numerosParidade++;
          } // fim do if

          if (i == CamadaEnlaceDadosHost2.ackPosicao.get(x)) {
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
  public static int[] camadaEnlaceDadosReceptoraControleDeErroCRC(int quadro[]) {
    String Polinomio = "100000100110000010001110110110111";
    StringBuilder quadroString = new StringBuilder();

    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadroSemControleDeErro = new ArrayList<Integer>();

    int tamanho =
        CamadaEnlaceDadosHost2.ackPosicao.get(CamadaEnlaceDadosHost2.ackPosicao.size() - 1);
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
      if (x < CamadaEnlaceDadosHost2.ackPosicao.size()) {
        if (i <= CamadaEnlaceDadosHost2.ackPosicao.get(x)) {
          if (i < CamadaEnlaceDadosHost2.ackPosicao.get(x) - 32) {
            quadroSemControleDeErro.add(quadros.get(i));
          } //fim do if

          if (i != CamadaEnlaceDadosHost2.ackPosicao.get(x)) { // ESSE IF SEPA NEM FUNCIONA / precisa
            quadroString.append(quadros.get(i));
          } //fim do if

          if (i == CamadaEnlaceDadosHost2.ackPosicao.get(x) - 1) {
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


    tamanho = tamanhoDaSequencia;
    inteiros = tamanho / 32;
    resto1 = tamanho - (inteiros * 32);
    tamanhoBytes = (int) Math.ceil((double) resto1 / 8);

    posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } //fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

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

    int tamanho =
        CamadaEnlaceDadosHost2.ackPosicao.get(CamadaEnlaceDadosHost2.ackPosicao.size() - 1) + 1;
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
      if (x < CamadaEnlaceDadosHost2.ackPosicao.size()) {
        if (i <= CamadaEnlaceDadosHost2.ackPosicao.get(x)) {
          if (i < CamadaEnlaceDadosHost2.ackPosicao.get(x)
              && !((posicao & (posicao - 1)) == 0 && posicao != 0)) {
            quadroSemControleDeErro.add(quadros.get(i));
          } //fim do if

          posicao++;

          if (i != CamadaEnlaceDadosHost2.ackPosicao.get(x)) { // ESSE IF SEPA NEM FUNCIONA / precisa
            quadroHamming.add(quadros.get(i));
          } //fim do if

          if (i == CamadaEnlaceDadosHost2.ackPosicao.get(x) - 1) {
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

    tamanho = tamanhoDaSequencia;
    inteiros = tamanho / 32;
    resto1 = tamanho - (inteiros * 32);
    tamanhoBytes = (int) Math.ceil((double) resto1 / 8);

    posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } //fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

    int checar = (posicoes.get(quadroControleDeErro.length - 1) + 1) / 8;
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } //fim do if

    return quadroControleDeErro;
  }//fim do metodo camadaEnlaceDadosReceptoraControleDeErroCodigoDeHamming

  /* ***************************************************************
  * Metodo: intParaArrayListDeBits
  * Funcao: Metodo que converte um inteiro em um ArrayList de bits.
  * Parametros: int numero
  * Retorno: ArrayList<Integer>
  *************************************************************** */
  public static ArrayList<Integer> intParaArrayListDeBits(int numero) {
    ArrayList<Integer> bitList = new ArrayList<>();

    // Extração dos bits do número
    while (numero > 0) {
      bitList.add(numero % 2);
      numero = numero / 2;
    } // fim do while

    // Reverter a lista para que os bits estejam na ordem correta
    Collections.reverse(bitList);

    return bitList;
  } // fim do metodo intParaArrayListDeBits
}// fim da classe CamadaEnlaceDadosHost1
