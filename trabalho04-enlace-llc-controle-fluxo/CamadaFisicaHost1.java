/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 19/06/2024
* Nome.............: CamadaFisicaHost1.java
* Funcao...........: Classe que simula a camada fisica transmissora.
*************************************************************** */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javafx.application.Platform;

public class CamadaFisicaHost1 {
  static MeioDeComunicacao mdc;
  private static int[] quadro;
  private ArrayList<Integer> posicoes;
  private int tamanhoDaSequencia;
  static int tipoDeCodificacao = 0;
  private static boolean erro;
  static int num = -1;
  static int numAntes = -1;
  static volatile boolean threadChecar = true;
  static Thread threadAtual;
  static Map<Integer, int[]> buffer = new HashMap<>();

  /* ***************************************************************
  * Metodo: comecar
  * Funcao: Metodo que inicia a thread
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public void comecar() {
    buffer = new HashMap<>();
    num = -1;
    numAntes = -1;
    if (CamadaEnlaceDadosHost1.tipoDeJanelaDeslizante == 0) {
      num = 0;
      numAntes = 0;
    }
    CamadaFisicaHost1.mdc = null;
    MeioDeComunicacao.cfr = null;
    CamadaFisicaHost2.cedr = null;
    int quociente = quadro.length / 4;
    int resto = quadro.length % 4;

    if (resto != 0) {
      quociente++;
    } // fim do if

    int[] fluxoBrutoDeBits = new int[quociente]; // Cria um vetor de inteiros com o tamanho do quociente
    Arrays.fill(fluxoBrutoDeBits, 0); // Preenche o vetor com zeros

    switch (tipoDeCodificacao) {
      case 0: // codificao binaria
        codificacaoBinaria(quadro);
        break;
      case 1: // codificacao manchester
        codificacaoManchester(quadro);
        break;
      case 2: // codificacao manchester diferencial
        codificacaoManchesterDiferencial(quadro);
        break;
    }// fim do switch/case

  } // fim do metodo comecar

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
      Principal.areaDeTextoHost1.appendText("\n\n" + asciiArte.toString());
    }); // fim do runLater
    CamadaFisicaHost1.quadro = quadro;
    comecar();

  } // fim do metodo camadaFisicaTransmissora

  /* ***************************************************************
  * Metodo: codificacaoBinaria
  * Funcao: Metodo que codifica o quadro em binario
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  private void codificacaoBinaria(int[] quadro) {

    Platform.runLater(() -> {
      Principal.areaDeTextoHost1.appendText("\n" + "Codificacao: Binaria" + "\n");
    }); // fim do runLater

    for (int i = 0; i < quadro.length; i++) {
      int num = quadro[i];
      int posicao = i;
      try {
        Thread.sleep(20);
      } catch (InterruptedException e) {

      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoHost1.appendText("\n" + "Fluxo bruto de bits" + "[" + posicao + "]"
            + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    if (mdc == null) {
      mdc = new MeioDeComunicacao();
    }
    mdc.meioDeComunicacao(quadro);
  } // fim do metodo codificacaoBinaria

  /* ***************************************************************
  * Metodo: codificacaoManchester
  * Funcao: Metodo que codifica o quadro em manchester
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  private void codificacaoManchester(int[] quadro) {
    int[] fluxo;

    int contador = 0;
    int indice = 0;
    int posicaoDoByte = 0;

    int tamanho = 0;

    if (CamadaEnlaceDadosHost1.tipoDeEnquadramento == 3) {
      tamanho = ManipularBits.checarBytesOcupados(quadro[quadro.length - 1]) * 8
          + 32 * (quadro.length - 1);
    } else {
      tamanho = CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo
          .get(CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo.size() - 1);
    } // fim do if
    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } // fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

    if (((posicoes.get(quadro.length - 1) + 1) / 8) <= 2) {
      fluxo = new int[(quadro.length * 2) - 1];
    } else {
      fluxo = new int[quadro.length * 2];
    } // fim do if

    for (int j = 0; j < quadro.length; j++) {
      for (int i = 0; i < (posicoes.get(j) + 1); i++) {
        switch (i) {
          case 0:
            posicaoDoByte = (posicoes.get(j) + 1) - 8;
            break;
          case 8:
            posicaoDoByte = (posicoes.get(j) + 1) - 16;
            break;
          case 16:
            posicaoDoByte = (posicoes.get(j) + 1) - 24;
            break;
          case 24:
            posicaoDoByte = (posicoes.get(j) + 1) - 32;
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
      Principal.areaDeTextoHost1.appendText("\n" + "Codificacao: Manchester" + "\n");
    }); // fim do runLater

    for (int i = 0; i < fluxo.length; i++) {
      int num = fluxo[i];
      int posicao = i;
      try {
        Thread.sleep(20);
      } catch (InterruptedException e) {

      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoHost1.appendText("\n" + "Fluxo bruto de bits" + "[" + posicao + "]"
            + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    if (CamadaEnlaceDadosHost1.tipoDeEnquadramento == 3) {
      int[] fluxoEnquadrado = adicionarFlagViolacaoDaCamadaFisica(fluxo);
      if (CamadaEnlaceDadosHost1.tipoDeEnquadramento == 3) {
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n\n" + "Enquadramento: Violacao da Camada Fisica" + "\n");
        }); // fim do runLater

        for (int i = 0; i < fluxoEnquadrado.length; i++) {
          int num = fluxoEnquadrado[i];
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
      int[] fluxoControle = adicionarControleDeErro(fluxoEnquadrado);
      adicionarControleDeFluxo(fluxoControle);

    } else {
      if (mdc == null) {
        mdc = new MeioDeComunicacao();
      }
      mdc.meioDeComunicacao(fluxo);
    } // fim do if
  } // fim do metodo codificacaoManchester

  /* ***************************************************************
  * Metodo: adicionarControleDeFluxo
  * Funcao: Metodo que adiciona o controle de fluxo
  * Parametros: int[] fluxo
  * Retorno: void
  *************************************************************** */
  private void adicionarControleDeFluxo(int[] fluxo) {
    switch (CamadaEnlaceDadosHost1.tipoDeJanelaDeslizante) {
      case 0: //protocolo de janela deslizante de 1 bit
        adicionarControleDeFluxoJanelaDeslizante1Bit(fluxo);
        break;
      case 1: //protocolo de janela deslizante go-back-n
        //codigo
        adicionarControleDeFluxoJanelaDeslizanteGoBackN(fluxo);
        break;
      case 2: //protocolo de janela deslizante com retransmissão seletiva
        //codigo
        adicionarControleDeFluxoJanelaDeslizanteComRetransmissaoSeletiva(fluxo);
        break;
    }//fim do switch/case
  }

  /* ***************************************************************
  * Metodo: adicionarControleDeFluxoJanelaDeslizante1Bit
  * Funcao: Metodo que adiciona o controle de fluxo para janela deslizante de 1 bit
  * Parametros: int[] fluxo
  * Retorno: void
  *************************************************************** */
  private void adicionarControleDeFluxoJanelaDeslizante1Bit(int[] fluxo) {
    tamanhoDaSequencia = 1;

    if (threadAtual != null && threadAtual.isAlive()) {
      threadChecar = false;
      threadAtual.interrupt(); // Interrompe a thread atual
    } // fim do if


    CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo = new ArrayList<Integer>();

    ArrayList<Integer> quadroControleDeFluxo =
        pegarQuadro(fluxo, numAntes, num, CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia);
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

    CamadaEnlaceDadosHost1.posicaoFimDeQuadro = new ArrayList<Integer>();

    if (CamadaEnlaceDadosHost1.tipoDeControleDeErro == 2
        || CamadaEnlaceDadosHost1.tipoDeControleDeErro == 3) {
      for (int i = 0; i < (num + 1) - numAntes; i++) {
        if (numAntes - 1 >= 0) {
          CamadaEnlaceDadosHost1.posicaoFimDeQuadro
              .add((CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes + i))
                  - (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes - 1)));
        } else {
          CamadaEnlaceDadosHost1.posicaoFimDeQuadro
              .add(CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes + i));
        } // fim do if
      } // fim do for
    } else {
      for (int i = 0; i < (num + 1) - numAntes; i++) {
        if (numAntes - 1 >= 0) {
          CamadaEnlaceDadosHost1.posicaoFimDeQuadro
              .add((CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes + i))
                  - (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes - 1) + 1));
        } else {
          CamadaEnlaceDadosHost1.posicaoFimDeQuadro
              .add(CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes + i));
        } // fim do if
      } // fim do for
    } // fim do if

    CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo.add(quadroControleDeFluxo.size());

    if (mdc == null) {
      mdc = new MeioDeComunicacao();
    } // fim do if

    threadChecar = true;

    Temporizador temporizador = new Temporizador(Integer.toString(numeroDeSeq), 10);
    Platform.runLater(() -> {
      CamadaEnlaceDadosHost1.temporizadores.add(temporizador);
      CamadaEnlaceDadosHost1.temporizadorMap.put(Integer.toString(numeroDeSeq), temporizador);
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
              CamadaEnlaceDadosHost1.temporizadores.add(novoTimer);
              CamadaEnlaceDadosHost1.temporizadorMap.put(Integer.toString(numeroDeSeq), novoTimer);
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

                  if (num < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size() - 1) {
                    num++;
                    numAntes++;
                    threadChecar = false;
                    adicionarControleDeFluxoJanelaDeslizante1Bit(fluxo);
                  } else {
                    threadChecar = false; // ?
                  } // fim do if
                } // fim do if
              } catch (InterruptedException | ExecutionException e) {

                Thread.currentThread().interrupt(); // Restaura a flag de interrupção

              } // fim do try/catch
            }); // fim do newThread
            newThread.start();

            mdc.meioDeComunicacao(resultado);

            try {
              newThread.join();
            } catch (InterruptedException e) {
              Thread.currentThread().interrupt(); // Restaura a flag de interrupção
            } // fim do try/catch
          } // fim do while
        } else if (estado == Temporizador.Estado.CONFIRMACAO_POSITIVA) {

          buffer.remove(numeroDeSeq);
          JanelaDeslizante1Bit.receberAck(numeroDeSeq);

          if (num < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size() - 1) {
            num++;
            numAntes++;
            adicionarControleDeFluxoJanelaDeslizante1Bit(fluxo);
          } else {

          } // fim do if
        } // fim do if
      } catch (InterruptedException | ExecutionException e) {
        Thread.currentThread().interrupt(); // Restaura a flag de interrupção
      } // fim do try/catch
    }); // fim do threadAtual
    threadAtual.start();

    mdc.meioDeComunicacao(resultado);
  } // fim do metodo adicionarControleDeFluxoJanelaDeslizante1Bit

  /* ***************************************************************
  * Metodo: adicionarControleDeFluxoJanelaDeslizanteGoBackN
  * Funcao: Metodo que adiciona o controle de fluxo para janela deslizante go-back-n
  * Parametros: int[] fluxo
  * Retorno: void
  *************************************************************** */
  private void adicionarControleDeFluxoJanelaDeslizanteGoBackN(int[] fluxo) {
    while (true) {
      if (JanelaDeslizanteGoBackN.podeEnviar()) {
        MeioDeComunicacao.controleDoMeio.acquireUninterruptibly();
        break;
      } else {
        try {
          Thread.sleep(1000);
        } catch (InterruptedException e) {

        } // fim do try/catch
      } // fim do if
    } // fim do while


    double n = Math.log(CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size() + 1) / Math.log(2);
    tamanhoDaSequencia = (int) Math.ceil(n);
    CamadaEnlaceDadosHost1.tamanhoDaSequencia = tamanhoDaSequencia;

    CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo = new ArrayList<Integer>();


    numAntes = JanelaDeslizanteGoBackN.getProximoNumeroDeSequencia();
    num = JanelaDeslizanteGoBackN.getProximoNumeroDeSequencia();

    ArrayList<Integer> quadroControleDeFluxo =
        pegarQuadro(fluxo, numAntes, num, CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia);

    int[] resultado;

    ArrayList<Integer> bitList = CamadaEnlaceDadosHost1
        .intParaArrayListDeBits(JanelaDeslizanteGoBackN.getProximoNumeroDeSequencia());

    for (int i = 0; i < tamanhoDaSequencia - bitList.size(); i++) {
      quadroControleDeFluxo.add(0);
    } // fim do for
    quadroControleDeFluxo.addAll(bitList);
    if (!buffer.containsKey(JanelaDeslizanteGoBackN.getProximoNumeroDeSequencia())) {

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

      buffer.put(JanelaDeslizanteGoBackN.getProximoNumeroDeSequencia(), resultado);

    } else {

      resultado = buffer.get(JanelaDeslizanteGoBackN.getProximoNumeroDeSequencia());
    } // fim do if

    int numeroDeSeq = JanelaDeslizanteGoBackN.getProximoNumeroDeSequencia();


    while (true) {
      if (JanelaDeslizanteGoBackN.podeEnviar()) {
        JanelaDeslizanteGoBackN.enviarPacote();
        if (!JanelaDeslizanteGoBackN.podeEnviar()) {
          CamadaEnlaceDadosHost1.ackChecando = false;
        } // fim do if

        break;
      } else {

        try {
          Thread.sleep(1000);
        } catch (InterruptedException e) {

        } // fim do try/catch
      } // fim do if
    } // fim do while

    CamadaEnlaceDadosHost1.posicaoFimDeQuadro = new ArrayList<Integer>();

    if (CamadaEnlaceDadosHost1.tipoDeControleDeErro == 2
        || CamadaEnlaceDadosHost1.tipoDeControleDeErro == 3) {
      for (int i = 0; i < (num + 1) - numAntes; i++) {

        if (numAntes - 1 >= 0) {
          CamadaEnlaceDadosHost1.posicaoFimDeQuadro
              .add((CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes + i))
                  - (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes - 1)));
        } else {
          CamadaEnlaceDadosHost1.posicaoFimDeQuadro
              .add(CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes + i));
        } // fim do if
      } // fim do for
    } else {
      for (int i = 0; i < (num + 1) - numAntes; i++) {

        if (numAntes - 1 >= 0) {
          CamadaEnlaceDadosHost1.posicaoFimDeQuadro
              .add((CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes + i))
                  - (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes - 1) + 1));
        } else {
          CamadaEnlaceDadosHost1.posicaoFimDeQuadro
              .add(CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes + i));
        } // fim do if
      } // fim do for
    } // fim do if

    CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo.add(quadroControleDeFluxo.size());

    if (mdc == null) {
      mdc = new MeioDeComunicacao();
    } // fim do if

    threadChecar = true;

    Temporizador temporizador = new Temporizador(Integer.toString(numeroDeSeq), 30);
    Platform.runLater(() -> {
      CamadaEnlaceDadosHost1.temporizadores.add(temporizador);
      CamadaEnlaceDadosHost1.temporizadorMap.put(Integer.toString(numeroDeSeq), temporizador);
      temporizador.start();
      JanelaDeslizanteGoBackN.timerRodando++;
    }); // fim do runLater

    threadAtual = new Thread(() -> {
      try {
        // Espera pela conclusão do CompletableFuture
        Temporizador.Estado estado = temporizador.getConclusaoFutura().get();

        // Realiza ações adicionais com base na conclusão do temporizador

        if (estado == Temporizador.Estado.EXPIRADO
            || estado == Temporizador.Estado.CONFIRMACAO_NEGATIVA) {

          CamadaEnlaceDadosHost1.ackChecando = true;

          if (num >= numeroDeSeq) { //! > sem o =

            if (CamadaEnlaceDadosHost1.temporizadorMap.get(String.valueOf(numeroDeSeq))
                .getEstado() != "RODANDO") {
              JanelaDeslizanteGoBackN.proximoNumeroDeSequencia = numeroDeSeq;
            } // fim do if
          } // fim do if

          JanelaDeslizanteGoBackN.timerRodando--;

        } else if (estado == Temporizador.Estado.CONFIRMACAO_POSITIVA) {

          buffer.remove(numeroDeSeq);
          JanelaDeslizanteGoBackN.receberAck(numeroDeSeq);
          JanelaDeslizanteGoBackN.timerRodando--;
        } // fim do if
      } catch (InterruptedException | ExecutionException e) {

        Thread.currentThread().interrupt(); // Restaura a flag de interrupção

      } // fim do try/catch
    }); // fim do threadAtual
    threadAtual.start();

    Thread minhaThread = new Thread(new Runnable() {
      @Override
      public void run() {
        while (true) {

          if (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
              .size() == CamadaEnlaceDadosHost2.pacotesRecebidos.size()) {
            if (JanelaDeslizanteGoBackN.contarAck != CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
                .size()) {
              Temporizador ultimoTimer = null;
              boolean gerarBreak = true;
              for (Map.Entry<String, Temporizador> entry : CamadaEnlaceDadosHost1.temporizadorMap
                  .entrySet()) {
                if (gerarBreak) {
                  ultimoTimer = entry.getValue();
                  if (ultimoTimer.getEstado().equals("RODANDO")) {
                    gerarBreak = false;
                  } // fim do if
                } // fim do if
              } // fim do for
              if (ultimoTimer.getEstado().equals("RODANDO")) {
                while (true) {
                  if (!ultimoTimer.getEstado().equals("RODANDO")) {
                    break;
                  } else {
                    try {
                      Thread.sleep(500);
                    } catch (InterruptedException e) {

                    } // fim do try/catch
                  } // fim do if
                } // fim do while
              } // fim do if
              if (ultimoTimer.getEstado().equals("CONFIRMACAO_POSITIVA")) {
                if (JanelaDeslizanteGoBackN.contarAck == CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
                    .size()) {

                  break;
                } // fim do if
              } else if (ultimoTimer.getEstado().equals("EXPIRADO")
                  || ultimoTimer.getEstado().equals("CONFIRMACAO_NEGATIVA")) {
                // Handle expired or negative confirmation
              } // fim do if
            } else {
              break;
            } // fim do if
          } // fim do if

          if (JanelaDeslizanteGoBackN
              .getProximoNumeroDeSequencia() < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
                  .size()) {
            adicionarControleDeFluxoJanelaDeslizanteGoBackN(fluxo);
            break;
          } else {
            try {
              Thread.sleep(1000);
            } catch (InterruptedException e) {

            } // fim do try/catch
          } // fim do if
        } // fim do while
      } // fim do metodo run
    }); // fim do minhaThread
    minhaThread.start();


    mdc.meioDeComunicacao(resultado);
  } // fim do metodo adicionarControleDeFluxoJanelaDeslizanteGoBackN

  /* ***************************************************************
  * Metodo: adicionarControleDeFluxoJanelaDeslizanteComRetransmissaoSeletiva
  * Funcao: Metodo que adiciona o controle de fluxo para janela deslizante com retransmissao seletiva
  * Parametros: int[] fluxo
  * Retorno: void
  *************************************************************** */
  private void adicionarControleDeFluxoJanelaDeslizanteComRetransmissaoSeletiva(int[] fluxo) {

    while (true) {
      if (JanelaDeslizanteRetransmissaoSeletiva.podeEnviar()) {
        MeioDeComunicacao.controleDoMeio.acquireUninterruptibly();
        break;
      } else {

        try {
          Thread.sleep(1000);
        } catch (InterruptedException e) {

        } // fim do try/catch
      } // fim do if
    } // fim do while


    double n = Math.log(CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size() + 1) / Math.log(2);
    tamanhoDaSequencia = (int) Math.ceil(n);
    CamadaEnlaceDadosHost1.tamanhoDaSequencia = tamanhoDaSequencia;

    CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo = new ArrayList<Integer>();



    numAntes = JanelaDeslizanteRetransmissaoSeletiva.getProximoNumeroDeSequencia();
    num = JanelaDeslizanteRetransmissaoSeletiva.getProximoNumeroDeSequencia();

    ArrayList<Integer> quadroControleDeFluxo =
        pegarQuadro(fluxo, numAntes, num, CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia);

    int[] resultado;

    ArrayList<Integer> bitList = CamadaEnlaceDadosHost1.intParaArrayListDeBits(
        JanelaDeslizanteRetransmissaoSeletiva.getProximoNumeroDeSequencia());

    for (int i = 0; i < tamanhoDaSequencia - bitList.size(); i++) {
      quadroControleDeFluxo.add(0);
    } // fim do for
    quadroControleDeFluxo.addAll(bitList);
    if (!buffer.containsKey(JanelaDeslizanteRetransmissaoSeletiva.getProximoNumeroDeSequencia())) {
      resultado = new int[(int) Math.ceil((double) quadroControleDeFluxo.size() / 32)];

      int k = 31;
      int j = 0;
      for (int i = 0; i < quadroControleDeFluxo.size(); i++) {
        if (k == -1) {
          k = 31;
          j++;
        }

        if (quadroControleDeFluxo.get(i) == 1) {
          resultado[j] = ManipularBits.adicionarBit1(resultado[j], k);
        } else {
          resultado[j] = ManipularBits.adicionarBit0(resultado[j], k);
        }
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
          CamadaEnlaceDadosHost1.ackChecando = false;
        }

        break;
      } else {

        try {
          Thread.sleep(1000);
        } catch (InterruptedException e) {

        } // fim do try/catch
      } // fim do if
    } // fim do while


    CamadaEnlaceDadosHost1.posicaoFimDeQuadro = new ArrayList<Integer>();

    if (CamadaEnlaceDadosHost1.tipoDeControleDeErro == 2
        || CamadaEnlaceDadosHost1.tipoDeControleDeErro == 3) {
      for (int i = 0; i < (num + 1) - numAntes; i++) {

        if (numAntes - 1 >= 0) {
          CamadaEnlaceDadosHost1.posicaoFimDeQuadro
              .add((CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes + i))
                  - (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes - 1)));
        } else {
          CamadaEnlaceDadosHost1.posicaoFimDeQuadro
              .add(CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes + i));
        } // fim do if
      } // fim do for
    } else {
      for (int i = 0; i < (num + 1) - numAntes; i++) {

        if (numAntes - 1 >= 0) {
          CamadaEnlaceDadosHost1.posicaoFimDeQuadro
              .add((CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes + i))
                  - (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes - 1) + 1));
        } else {
          CamadaEnlaceDadosHost1.posicaoFimDeQuadro
              .add(CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(numAntes + i));
        } // fim do if
      } // fim do for
    } // fim do if

    CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo.add(quadroControleDeFluxo.size());

    if (mdc == null) {
      mdc = new MeioDeComunicacao();
    } // fim do if

    threadChecar = true;

    Temporizador temporizador = new Temporizador(Integer.toString(numeroDeSeq), 30);
    Platform.runLater(() -> {
      CamadaEnlaceDadosHost1.temporizadores.add(temporizador);
      CamadaEnlaceDadosHost1.temporizadorMap.put(Integer.toString(numeroDeSeq), temporizador);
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
        } // fim do if
      } catch (InterruptedException | ExecutionException e) {

        Thread.currentThread().interrupt(); // Restaura a flag de interrupção

      } // fim do try/catch
    });
    threadAtual.start();



    Thread minhaThread = new Thread(new Runnable() {
      @Override
      public void run() {
        while (true) {


          if (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
              .size() == CamadaEnlaceDadosHost2.pacotesRecebidos.size()) {
            if (JanelaDeslizanteRetransmissaoSeletiva.contarAck != CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
                .size()) {
              Temporizador ultimoTimer = null;
              boolean gerarBreak = true;
              for (Map.Entry<String, Temporizador> entry : CamadaEnlaceDadosHost1.temporizadorMap
                  .entrySet()) {
                if (gerarBreak) {
                  ultimoTimer = entry.getValue();
                  if (ultimoTimer.getEstado().equals("RODANDO")) {
                    gerarBreak = false;
                  } // fim do if
                } // fim do if
              } // fim do for
              if (ultimoTimer.getEstado().equals("RODANDO")) {
                while (true) {
                  if (!ultimoTimer.getEstado().equals("RODANDO")) {
                    break;
                  } else {
                    try {
                      Thread.sleep(500);
                    } catch (InterruptedException e) {

                    } // fim do try/catch
                  } // fim do if
                } // fim do while
              } // fim do if
              if (ultimoTimer.getEstado().equals("CONFIRMACAO_POSITIVA")) {
                if (JanelaDeslizanteRetransmissaoSeletiva.contarAck == CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
                    .size()) {

                  break;
                }
              } else if (ultimoTimer.getEstado().equals("EXPIRADO")
                  || ultimoTimer.getEstado().equals("CONFIRMACAO_NEGATIVA")) {
                // Handle expired or negative confirmation
              } // fim do if
            } else {
              break;
            } // fim do if
          } // fim do if

          if (JanelaDeslizanteRetransmissaoSeletiva
              .getProximoNumeroDeSequencia() < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
                  .size()) {
            adicionarControleDeFluxoJanelaDeslizanteComRetransmissaoSeletiva(fluxo);
            break;
          } else {

            try {
              Thread.sleep(1000);
            } catch (InterruptedException e) {

            } // fim do try/catch
          } // fim do if
        } // fim do while
      } // fim do metodo run
    }); // fim do minhaThread
    minhaThread.start();


    mdc.meioDeComunicacao(resultado);

  } // fim do metodo adicionarControleDeFluxoJanelaDeslizanteComRetransmissaoSeletiva

  /* ***************************************************************
  * Metodo: codificacaoManchesterDiferencial
  * Funcao: Metodo que codifica o quadro em manchester diferencial
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  private void codificacaoManchesterDiferencial(int[] quadro) {
    int[] fluxo;

    int tamanho = 0;

    if (CamadaEnlaceDadosHost1.tipoDeEnquadramento == 3) {
      tamanho = ManipularBits.checarBytesOcupados(quadro[quadro.length - 1]) * 8
          + 32 * (quadro.length - 1);
    } else {
      tamanho = CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo
          .get(CamadaEnlaceDadosHost1.posicaoFimDeQuadroFluxo.size() - 1);
    } // fim do if

    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } // fim do for
    posicoes.add((tamanhoBytes * 8) - 1);

    if (((posicoes.get(quadro.length - 1) + 1) / 8) <= 2) {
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
      Principal.areaDeTextoHost1.appendText("\n" + "Codificacao: Manchester Diferencial" + "\n");
    }); // fim do runLater

    for (int i = 0; i < fluxo.length; i++) {
      int num = fluxo[i];
      int posicao = i;
      try {
        Thread.sleep(20);
      } catch (InterruptedException e) {

      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoHost1.appendText("\n" + "Fluxo bruto de bits" + "[" + posicao + "]"
            + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    if (CamadaEnlaceDadosHost1.tipoDeEnquadramento == 3) {
      int[] fluxoEnquadrado = adicionarFlagViolacaoDaCamadaFisica(fluxo);
      if (CamadaEnlaceDadosHost1.tipoDeEnquadramento == 3) {
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n\n" + "Enquadramento: Violacao da Camada Fisica" + "\n");
        }); // fim do runLater

        for (int i = 0; i < fluxoEnquadrado.length; i++) {
          int num = fluxoEnquadrado[i];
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
      int[] fluxoControle = adicionarControleDeErro(fluxoEnquadrado);
      adicionarControleDeFluxo(fluxoControle);
    } else {
      if (mdc == null) {
        mdc = new MeioDeComunicacao();
      }
      mdc.meioDeComunicacao(fluxo);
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
    } // fim do for

    int tamanho = (int) Math.ceil((double) somaBytes / 3);
    int resto = somaBytes % 3;
    if (resto == 0) {
      resto = 3;
    } // fim do if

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
          } // fim do if
          pos++;
          if (pos == 32) {
            k++;
            pos = 0;
          } // fim do if

          contador++;

          if (k == quadroDesenquadrado.length - 1) {
            divisaoPadrao = (resto * 8) / 4;
          } // fim do if

          if (contador == divisaoPadrao) {
            quadroDesenquadrado[k] = ManipularBits.adicionarBit1(quadroDesenquadrado[k], 0);
            quantidadeBits++;
            if (pos != (((divisaoPadrao * 4) + 8) - 1)) {
              quadroDesenquadrado[k] =
                  ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
            } // fim do if
            pos++;

            if (pos == 32) {
              k++;
              pos = 0;
            } // fim do if

            quadroDesenquadrado[k] = ManipularBits.adicionarBit1(quadroDesenquadrado[k], 0);
            quantidadeBits++;
            if (pos != (((divisaoPadrao * 4) + 8) - 1)) {
              quadroDesenquadrado[k] =
                  ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
            } // fim do if
            pos++;

            CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.add(quantidadeBits);

            if (pos == 32) {
              k++;
              pos = 0;
            } // fim do if

            contador = 0;
          } // fim do if

        } else {
          quadroDesenquadrado[k] = ManipularBits.adicionarBit0(quadroDesenquadrado[k], 0);
          quantidadeBits++;
          if (pos != (((divisaoPadrao * 4) + 8) - 1)) {
            quadroDesenquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
          } // fim do if
          pos++;
          if (pos == 32) {
            k++;
            pos = 0;
          } // fim do if

          contador++;


          if (k == quadroDesenquadrado.length - 1) {
            divisaoPadrao = (resto * 8) / 4;
          } // fim do if

          if (contador == divisaoPadrao) {
            quadroDesenquadrado[k] = ManipularBits.adicionarBit1(quadroDesenquadrado[k], 0);
            quantidadeBits++;
            if (pos != (((divisaoPadrao * 4) + 8) - 1)) {
              quadroDesenquadrado[k] =
                  ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
            } // fim do if
            pos++;

            if (pos == 32) {
              k++;
              pos = 0;
            } // fim do if

            quadroDesenquadrado[k] = ManipularBits.adicionarBit1(quadroDesenquadrado[k], 0);
            quantidadeBits++;
            if (pos != (((divisaoPadrao * 4) + 8) - 1)) {
              quadroDesenquadrado[k] =
                  ManipularBits.deslocarParaEsquerda(quadroDesenquadrado[k], 1);
            } // fim do if
            pos++;

            CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.add(quantidadeBits);

            if (pos == 32) {
              k++;
              pos = 0;
            } // fim do if

            contador = 0;
          } // fim do if
        } // fim do if
      } // fim do for
    } // fim do for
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
    switch (CamadaEnlaceDadosHost1.tipoDeControleDeErro) {
      case 0: //bit de paridade par
        quadroErro = adicionarControleDeErroBitParidadePar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n\n" + "Controle de Erro: Bit de Paridade (Par)" + "\n");
        }); // fim do runLater
        break;
      case 1: //bit de paridade impar
        quadroErro = adicionarControleDeErroBitParidadeImpar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n\n" + "Controle de Erro: Bit de Paridade (Impar)" + "\n");
        }); // fim do runLater
        break;
      case 2: //CRC
        quadroErro = adicionarControleDeErroCRC(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1.appendText("\n\n" + "Controle de Erro: CRC" + "\n");
        }); // fim do runLater
        break;
      case 3: //codigo de Hamming
        quadroErro = adicionarControleDeErroCodigoDeHamming(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n\n" + "Controle de Erro: Codigo de Hamming" + "\n");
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
        Principal.areaDeTextoHost1.appendText("\n" + "Quadro com Controle de Erro" + "[" + posicao
            + "]" + ": " + ManipularBits.mostrarBits(num));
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

        if (y < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size()) {
          if (quantidade == CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(y)) {
            posicaoQuadros.add(quadros.size());

            if (numerosParidade % 2 == 0) {
              quadros.add(0);
            } else {
              quadros.add(1);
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
      } // fim do if

      if (quadros.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      } // fim do if
      k--;
    } // fim do for

    int checar =
        ManipularBits.checarBytesOcupados(quadroControleDeErro[quadroControleDeErro.length - 1]);
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } // fim do if

    CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia = posicaoQuadros;
    return quadroControleDeErro;
  }// fim do metodo adicionarControleDeErroBitParidadePar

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

        if (y < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size()) {
          if (quantidade == CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(y)) {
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
      } // fim do if

      if (quadros.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      } // fim do if
      k--;
    } // fim do for

    int checar =
        ManipularBits.checarBytesOcupados(quadroControleDeErro[quadroControleDeErro.length - 1]);
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } // fim do if

    CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia = posicaoQuadros;
    return quadroControleDeErro;
  } // fim do metodo adicionarControleDeErroBitParidadeImpar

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

        if (y < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size()) {
          if (quantidade == CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(y)) {
            quadroString.append("00000000000000000000000000000000"); //32 zeros
            String resto =
                CamadaEnlaceDadosHost1.encontrarResto(Polinomio, quadroString.toString());
            CamadaEnlaceDadosHost1.sobrepor(quadroString, resto);
            CamadaEnlaceDadosHost1.adicionarNumeros(quadroString, quadros);
            posicaoQuadros.add(quadros.size());
            quadroString = new StringBuilder();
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
      } // fim do if

      if (quadros.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      } // fim do if
      k--;
    } // fim do for

    int checar =
        ManipularBits.checarBytesOcupados(quadroControleDeErro[quadroControleDeErro.length - 1]);
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } // fim do if

    CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia = posicaoQuadros;
    return quadroControleDeErro;
  }// fim do metodo adicionarControleDeErroCRC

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
          } // fim do while
          quadros.add(bitLido);
          posicao++;
        } else {
          // O numero nao e uma potencia de 2
          quadros.add(bitLido);
          posicao++;
        } // fim do if
        quantidade++;

        if (y < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size()) {
          if (quantidade == CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(y)) {
            ArrayList<ArrayList<Integer>> resultadoK =
                CamadaEnlaceDadosHost1.calcularPotencias(quadros);
            ArrayList<ArrayList<Integer>> posicoesParidade =
                CamadaEnlaceDadosHost1.criarArrayListDePosicoes(resultadoK);

            CamadaEnlaceDadosHost1.atualizarArrayList(posicoesParidade, quadros);

            quadrosHamming.addAll(quadros);
            posicaoQuadros.add(quadrosHamming.size());
            posicao = 1;
            quadros.clear();
            y++;
          } // fim do if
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
      } // fim do if

      if (quadrosHamming.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      }
      k--;
    } // fim do for

    int checar =
        ManipularBits.checarBytesOcupados(quadroControleDeErro[quadroControleDeErro.length - 1]);
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } // fim do if

    CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia = posicaoQuadros;
    return quadroControleDeErro;
  } // fim do metodo adicionarControleDeErroCodigoDeHamming

  /* ***************************************************************
  * Metodo: camadaFisicaReceptoraAck
  * Funcao: Metodo que recebe o ack da camada fisica
  * Parametros: int[] fluxoBrutoDeBits
  * Retorno: void
  *************************************************************** */
  public static void camadaFisicaReceptoraAck(int[] fluxoBrutoDeBits) {
    Platform.runLater(() -> {
      Principal.areaDeTextoHost1.appendText("\n");
    }); // fim do runLater

    for (int i = 0; i < fluxoBrutoDeBits.length; i++) {
      int num = fluxoBrutoDeBits[i];
      int posicao = i;
      try {
        Thread.sleep(20);
      } catch (InterruptedException e) {

      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoHost1.appendText("\n" + "Fluxo bruto de bits" + "[" + posicao + "]"
            + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    erro = false;
    int quadroAck[] = null;

    switch (CamadaFisicaHost2.tipoDeDecodificacao) {
      case 0: // decodificao binaria
        quadroAck = decodificacaoBinaria(fluxoBrutoDeBits);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1.appendText("\n\n" + "Decodificacao: Binaria" + "\n");
        }); // fim do runLater
        break;
      case 1: // decodificacao manchester
        quadroAck = decodificacaoManchester(fluxoBrutoDeBits);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1.appendText("\n\n" + "Decodificacao: Manchester" + "\n");
        }); // fim do runLater
        break;
      case 2: // decodificacao manchester diferencial
        quadroAck = decodificacaoManchesterDiferencial(fluxoBrutoDeBits);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n\n" + "Decodificacao: Manchester Diferencial" + "\n");
        }); // fim do runLater
        break;
    }// fim do switch/case

    if (quadroAck != null) {
      for (int i = 0; i < quadroAck.length; i++) {
        int num = quadroAck[i];
        int posicao = i;
        try {
          Thread.sleep(20);
        } catch (InterruptedException e) {

        } // fim do try/catch
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1.appendText(
              "\n" + "quadroAck" + "[" + posicao + "]" + ": " + ManipularBits.mostrarBits(num));
        }); // fim do runLater
      } // fim do for
    } // fim do if

    CamadaEnlaceDadosHost1.receberAck(quadroAck);
  }

  /* ***************************************************************
  * Metodo: decodificacaoBinaria
  * Funcao: Metodo que decodifica o fluxo bruto de bits em binario
  * Parametros: int[] fluxoBrutoDeBits
  * Retorno: int[]
  *************************************************************** */
  private static int[] decodificacaoBinaria(int[] fluxoBrutoDeBits) {
    return fluxoBrutoDeBits;
  } // fim do metodo decodificacaoBinaria

  /* ***************************************************************
  * Metodo: decodificacaoManchester
  * Funcao: Metodo que decodifica o fluxo bruto de bits em manchester
  * Parametros: int[] fluxoBrutoDeBits
  * Retorno: int[]
  *************************************************************** */
  private static int[] decodificacaoManchester(int[] fluxo) {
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
  private static int[] decodificacaoManchesterDiferencial(int[] fluxo) {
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

  /* ***************************************************************
  * Metodo: removerControleDeErro
  * Funcao: Metodo que remove o controle de erro
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public static int[] removerControleDeErro(int quadro[]) {
    int[] quadroErro = null;

    switch (CamadaEnlaceDadosHost1.tipoDeControleDeErro) {
      case 0: //bit de paridade par
        quadroErro = removerControleDeErroBitDeParidadePar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n\n" + "Controle de Erro Ack: Bit de Paridade (Par)" + "\n");
        }); // fim do runLater
        break;
      case 1: //bit de paridade impar
        quadroErro = removerControleDeErroBitDeParidadeImpar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n\n" + "Controle de Erro Ack: Bit de Paridade (Impar)" + "\n");
        }); // fim do runLater
        break;
      case 2: //CRC
        quadroErro = removerControleDeErroCRC(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1.appendText("\n\n" + "Controle de Erro Ack: CRC" + "\n");
        }); // fim do runLater
        break;
      case 3: //codigo de hamming
        quadroErro = removerControleDeErroCodigoDeHamming(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n\n" + "Controle de Erro Ack: Codigo de Hamming" + "\n");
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
        Principal.areaDeTextoHost1.appendText("\n" + "Quadro sem o Controle de Erro" + "[" + posicao
            + "]" + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    return quadroErro;
  }//fim do metodo camadaEnlaceDadosReceptoraControleDeErro

  /* ***************************************************************
  * Metodo: removerControleDeErroBitDeParidadePar
  * Funcao: Metodo que remove o controle de erro bit de paridade par
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public static int[] removerControleDeErroBitDeParidadePar(int quadro[]) {
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadroSemControleDeErro = new ArrayList<Integer>();
    int numerosParidade = 0;

    for (int i = 0; i < quadro.length; i++) {
      for (int j = (ManipularBits.posicaoByteEsquerdo(quadro[i]) * 8) - 1; j >= 0; j--) {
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
    } //fim do for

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

    int checar =
        ManipularBits.checarBytesOcupados(quadroControleDeErro[quadroControleDeErro.length - 1]);
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } //fim do if

    return quadroControleDeErro;
  }//fim do metodo CamadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar

  /* ***************************************************************
  * Metodo: removerControleDeErroBitDeParidadeImpar
  * Funcao: Metodo que remove o controle de erro bit de paridade impar
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public static int[] removerControleDeErroBitDeParidadeImpar(int quadro[]) {
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadroSemControleDeErro = new ArrayList<Integer>();
    int numerosParidade = 0;

    for (int i = 0; i < quadro.length; i++) {
      for (int j = (ManipularBits.posicaoByteEsquerdo(quadro[i]) * 8) - 1; j >= 0; j--) {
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

    int checar =
        ManipularBits.checarBytesOcupados(quadroControleDeErro[quadroControleDeErro.length - 1]);
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } //fim do if

    return quadroControleDeErro;
  }//fim do metodo CamadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar

  /* ***************************************************************
  * Metodo: removerControleDeErroCRC
  * Funcao: Metodo que remove o controle de erro CRC
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public static int[] removerControleDeErroCRC(int quadro[]) {
    String Polinomio = "100000100110000010001110110110111";

    StringBuilder quadroString = new StringBuilder();

    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadroSemControleDeErro = new ArrayList<Integer>();

    for (int i = 0; i < quadro.length; i++) {
      for (int j = (ManipularBits.posicaoByteEsquerdo(quadro[i]) * 8) - 1; j >= 0; j--) {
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
            String resto =
                CamadaEnlaceDadosHost2.encontrarResto(Polinomio, quadroString.toString());

            for (int l = 0; l < resto.length(); l++) {
              // Verifica se o caractere atual e diferente de '0'
              if (resto.charAt(l) != '0') {
                erro = true;
                break; // Se encontrar um caractere diferente de '0', interrompe o loop
              } //fim do if
            } //fim do for

            // Se nao encontrou nenhum caractere diferente de '0', imprime "TUDO CERTO NAO TEM ERRO"
            if (!erro) {
            } // fim do if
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

    int checar =
        ManipularBits.checarBytesOcupados(quadroControleDeErro[quadroControleDeErro.length - 1]);
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } //fim do if

    return quadroControleDeErro;
  }//fim do metodo CamadaEnlaceDadosReceptoraControleDeErroCRC

  /* ***************************************************************
  * Metodo: removerControleDeErroCodigoDeHamming
  * Funcao: Metodo que remove o controle de erro codigo de hamming
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public static int[] removerControleDeErroCodigoDeHamming(int quadro[]) {
    ArrayList<Integer> quadros = new ArrayList<Integer>();
    ArrayList<Integer> quadroSemControleDeErro = new ArrayList<Integer>();
    ArrayList<Integer> quadroHamming = new ArrayList<Integer>();

    for (int i = 0; i < quadro.length; i++) {
      for (int j = (ManipularBits.posicaoByteEsquerdo(quadro[i]) * 8) - 1; j >= 0; j--) {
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
          } // fim do if

          posicao++;

          if (i != CamadaEnlaceDadosHost2.ackPosicao.get(x)) { // ESSE IF SEPA NEM FUNCIONA / precisa
            quadroHamming.add(quadros.get(i));
          } // fim do if

          if (i == CamadaEnlaceDadosHost2.ackPosicao.get(x) - 1) {
            //REALIZAR CALCULO PARA VER SE O RESTO TAH CERTO

            ArrayList<ArrayList<Integer>> resultadoK =
                CamadaEnlaceDadosHost2.calcularPotencias(quadroHamming);
            ArrayList<ArrayList<Integer>> posicoesParidade =
                CamadaEnlaceDadosHost2.criarArrayListDePosicoes(resultadoK);

            verificarBitParidade(posicoesParidade, quadroHamming);

            quadroHamming = new ArrayList<Integer>();
            posicao = 1;
            x++;
          } // fim do if
        } // fim do if
      } // fim do if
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
      } // fim do if

      if (quadroSemControleDeErro.get(i) == 1) {
        quadroControleDeErro[j] = ManipularBits.adicionarBit1(quadroControleDeErro[j], k);
      } else {
        quadroControleDeErro[j] = ManipularBits.adicionarBit0(quadroControleDeErro[j], k);
      } // fim do if
      k--;
    } // fim do for

    int checar =
        ManipularBits.checarBytesOcupados(quadroControleDeErro[quadroControleDeErro.length - 1]);
    if (checar != 4 && k >= 7) {
      quadroControleDeErro[quadroControleDeErro.length - 1] = ManipularBits.deslocarParaDireita(
          quadroControleDeErro[quadroControleDeErro.length - 1], 32 - checar * 8);
    } // fim do if

    return quadroControleDeErro;

  }//fim do metodo CamadaEnlaceDadosReceptoraControleDeErroCodigoDeHamming

  /* ***************************************************************
  * Metodo: verificarBitParidade
  * Funcao: Metodo que verifica o bit de paridade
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
        } // fim do if
      } // fim do for
      // Verifica se o bit de paridade inserido esta correto
      if (contagemUns % 2 == 0 && Y.get((int) (Math.pow(2, i) - 1)) == 0) {
      } else if (contagemUns % 2 == 1 && Y.get((int) (Math.pow(2, i) - 1)) == 1) {
      } else {
        erro = true;
      } // fim do if
    } // fim do for
  } // fim do metodo verificarBitParidade

  /* ***************************************************************
  * Metodo: pegarQuadro
  * Funcao: Metodo que pega o quadro
  * Parametros: int[] quadro, int numAntes, int num, ArrayList<Integer> posicoesArray
  * Retorno: ArrayList<Integer>
  *************************************************************** */
  public static ArrayList<Integer> pegarQuadro(int[] quadro, int numAntes, int num,
      ArrayList<Integer> posicoesArray) {

    int tamanho = 0;
    if (CamadaEnlaceDadosHost1.tipoDeControleDeErro == 2) {
      tamanho = posicoesArray.get(posicoesArray.size() - 1);
    } else {
      tamanho = posicoesArray.get(posicoesArray.size() - 1) + 1;
    } // fim do if
    int inteiros = tamanho / 32;
    int resto = tamanho - (inteiros * 32);
    int tamanhoBytes = (int) Math.ceil((double) resto / 8);

    ArrayList<Integer> posicoes = new ArrayList<Integer>();
    for (int i = 0; i < inteiros; i++) {
      posicoes.add(31);
    } // fim do for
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
      if (CamadaEnlaceDadosHost1.tipoDeControleDeErro == 2
          || CamadaEnlaceDadosHost1.tipoDeControleDeErro == 3) {
        ultimaPosicao = posicoesArray.get(numAntes - 1); //+ 1;
      } else {
        ultimaPosicao = posicoesArray.get(numAntes - 1) + 1;
      } // fim do if
    } // fim do if


    ArrayList<Integer> subLista = new ArrayList<Integer>();
    if (CamadaEnlaceDadosHost1.tipoDeControleDeErro == 2
        || CamadaEnlaceDadosHost1.tipoDeControleDeErro == 3) {
      subLista = new ArrayList<>(quadros.subList(ultimaPosicao, posicao));
    } else {
      subLista = new ArrayList<>(quadros.subList(ultimaPosicao, posicao + 1)); // posicao+1
    } // fim do if



    return subLista;
  } // fim do metodo pegarQuadro
} // fim da classe CamadaFisicaHost1
