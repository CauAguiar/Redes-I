/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 19/06/2024
* Nome.............: CamadaFisicaHost2.java
* Funcao...........: Classe que simula a camada fisica receptora.
*************************************************************** */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class CamadaFisicaHost2 extends Thread {
  static CamadaEnlaceDadosHost2 cedr;
  private int[] fluxoBrutoDeBits;
  static boolean erro = false;
  static int tipoDeDecodificacao = 0;
  static ArrayList<Integer> posicoes;

  /* ***************************************************************
  * Metodo: run
  * Funcao: Metodo que inicia a thread
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public void run() {
    erro = false;

    switch (tipoDeDecodificacao) {
      case 0: // decodificao binaria
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n\n" + "Decodificacao: Binaria" + "\n");
        }); // fim do runLater
        decodificacaoBinaria(fluxoBrutoDeBits);
        break;
      case 1: // decodificacao manchester
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n\n" + "Decodificacao: Manchester" + "\n");
        }); // fim do runLater
        decodificacaoManchester(fluxoBrutoDeBits);
        break;
      case 2: // decodificacao manchester diferencial
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n\n" + "Decodificacao: Manchester Diferencial" + "\n");
        }); // fim do runLater
        decodificacaoManchesterDiferencial(fluxoBrutoDeBits);
        break;
    }// fim do switch/case
  }// fim do metodo run

  /* ***************************************************************
  * Metodo: camadaFisicaReceptora
  * Funcao: Metodo que recebe o fluxo bruto de bits
  * Parametros: int[] fluxoBrutoDeBits
  * Retorno: void
  *************************************************************** */
  public void camadaFisicaReceptora(int[] fluxoBrutoDeBits) {
    this.fluxoBrutoDeBits = fluxoBrutoDeBits;

    Platform.runLater(() -> {
      Principal.areaDeTextoHost2.appendText("\n");
    }); // fim do runLater

    for (int i = 0; i < fluxoBrutoDeBits.length; i++) {
      int num = fluxoBrutoDeBits[i];
      int posicao = i;
      try {
        Thread.sleep(20);
      } catch (InterruptedException e) {

      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoHost2.appendText("\n" + "Fluxo bruto de bits" + "[" + posicao + "]"
            + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    if (getState() == Thread.State.NEW) {

      start();
    } else {

      run();
    }

  } // fim do metodo camadaFisicaReceptora

  /* ***************************************************************
  * Metodo: decodificacaoBinaria
  * Funcao: Metodo que decodifica o fluxo bruto de bits em binario
  * Parametros: int[] fluxoBrutoDeBits
  * Retorno: int[]
  *************************************************************** */
  private void decodificacaoBinaria(int[] fluxoBrutoDeBits) {
    for (int i = 0; i < fluxoBrutoDeBits.length; i++) {
      int num = fluxoBrutoDeBits[i];
      int posicao = i;
      try {
        Thread.sleep(20);
      } catch (InterruptedException e) {

      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoHost2.appendText(
            "\n" + "quadro" + "[" + posicao + "]" + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    if (cedr == null) {
      cedr = new CamadaEnlaceDadosHost2();
    }
    cedr.camadaEnlaceDadosReceptora(fluxoBrutoDeBits);
  } // fim do metodo decodificacaoBinaria

  /* ***************************************************************
  * Metodo: decodificacaoManchester
  * Funcao: Metodo que decodifica o fluxo bruto de bits em manchester
  * Parametros: int[] fluxoBrutoDeBits
  * Retorno: int[]
  *************************************************************** */
  private void decodificacaoManchester(int[] fluxo) {
    if (CamadaEnlaceDadosHost2.tipoDeEnquadramento == 3) {
      int[] quadroControleDeFluxo = removerControleDeFluxo(fluxo);

      if (quadroControleDeFluxo == null) {
        return;
      }

      erro = false;
      int[] quadroControle = removerControleDeErro(quadroControleDeFluxo);
      // if (erro || AnimacaoFluxoDeBits.ocorreuErro == true) {
      //   //!return null;
      // } //fim do if

      if (erro == true) {
        Principal.areaDeTextoHost2.appendText("\n" + "Erro na transmissao" + "\n");
      } else if (erro == false && CamadaEnlaceDadosHost2.ocorreuErroGeral == true) {
        Principal.areaDeTextoHost2
            .appendText("\n" + "Erro nao detectado pelo controle de erro" + "\n");
      }

      int[] quadroDesenquadrado = removerFlagViolacaoDaCamadaFisica(quadroControle);
      fluxo = new int[quadroDesenquadrado.length];
      fluxo = quadroDesenquadrado;

      Platform.runLater(() -> {
        Principal.areaDeTextoHost2
            .appendText("\n\n" + "Desenquadramento: Violacao da Camada Fisica" + "\n");
      }); // fim do runLater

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
    } // fim do if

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

    for (int i = 0; i < quadro.length; i++) {
      int num = quadro[i];
      int posicao = i;
      try {
        Thread.sleep(20);
      } catch (InterruptedException e) {

      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoHost2.appendText(
            "\n" + "quadro" + "[" + posicao + "]" + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    if (cedr == null) {
      cedr = new CamadaEnlaceDadosHost2();
    }
    cedr.camadaEnlaceDadosReceptora(quadro);

  } // fim do metodo decodificacaoManchester

  /* ***************************************************************
  * Metodo: removerControleDeFluxo
  * Funcao: Metodo que remove o controle de fluxo do fluxo de bits
  * Parametros: int[] fluxo
  * Retorno: int[]
  *************************************************************** */
  private int[] removerControleDeFluxo(int[] fluxo) {
    int[] resultado = null;
    switch (CamadaEnlaceDadosHost1.tipoDeJanelaDeslizante) {
      case 0: //protocolo de janela deslizante de 1 bit
        resultado = removerControleDeFluxoJanelaDeslizante1Bit(fluxo);
        break;
      case 1: //protocolo de janela deslizante go-back-n
        //codigo
        resultado = removerControleDeFluxoJanelaDeslizanteGoBackN(fluxo);
        break;
      case 2: //protocolo de janela deslizante com retransmissão seletiva
        //codigo
        resultado = removerControleDeFluxoJanelaDeslizanteComRetransmissaoSeletiva(fluxo);
        break;
    }//fim do switch/case
    return resultado;
  } // fim do metodo removerControleDeFluxo

  /* ***************************************************************
  * Metodo: removerControleDeFluxoJanelaDeslizante1Bit
  * Funcao: Metodo que implementa o controle de fluxo do protocolo de janela deslizante de 1 bit
  * Parametros: int[] fluxo
  * Retorno: int[]
  *************************************************************** */
  private int[] removerControleDeFluxoJanelaDeslizante1Bit(int[] fluxo) {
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



    for (int i = 0; i < fluxo.length; i++) {
      for (int j = posicoes.get(i); j >= 0; j--) {
        int bitLido = ManipularBits.lerBit(fluxo[i], j);
        quadros.add(bitLido);
      } // fim do for
    } // fim do for

    while (quadros.size() != tamanho) {
      quadros.remove(quadros.size() - 1);
    } // fim do while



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

    boolean erroQuadro = CamadaEnlaceDadosHost2
        .camadaEnlaceDadosReceptoraControleDeErroQuadroUnico(quadroParaVerErro);



    if (JanelaDeslizante1Bit.sequenciaEstaNaJanela(seqNum)) {

      if (erroQuadro) {
        if (AnimacaoFluxoDeBits.ocorreuErro == true) {
          CamadaEnlaceDadosHost2.ocorreuErroGeral = true;

          Platform.runLater(() -> {
            Principal.areaDeTextoHost2
                .appendText("\n" + "O quadro recebido possui erro e nao foi detectado.");
          }); // fim do runLater
        } else {
          Platform.runLater(() -> {
            Principal.areaDeTextoHost2.appendText("\n" + "O quadro recebido nao possui erro.");
          }); // fim do runLater
        } //fim do if
        CamadaEnlaceDadosHost2.ultimoNumDeSequenciaAceito = seqNum;
        CamadaEnlaceDadosHost2.pacotesRecebidos.put(CamadaEnlaceDadosHost2.pacotesRecebidos.size(),
            quadros);
        JanelaDeslizante1Bit.receberPacote(seqNum);

        if (seqNum == 0) {

          int[] ack = new int[1];
          ack[0] = ManipularBits.adicionarBit0(ack[0], 7);
          int[] ackComControle = adicionarControleDeErro(ack, 1);
          CamadaFisicaHost2.camadaFisicaTransmissoraAck(ackComControle);

        } else {
          int[] ack = new int[1];
          ack[0] = ManipularBits.adicionarBit1(ack[0], 7);
          int[] ackComControle = adicionarControleDeErro(ack, 1);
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



      if (CamadaEnlaceDadosHost2.ultimoNumDeSequenciaAceito == seqNum) {


        if (seqNum == 0) {

          int[] ack = new int[1];
          ack[0] = ManipularBits.adicionarBit0(ack[0], 7);
          int[] ackComControle = adicionarControleDeErro(ack, 1);
          CamadaFisicaHost2.camadaFisicaTransmissoraAck(ackComControle);

        } else {
          int[] ack = new int[1];
          ack[0] = ManipularBits.adicionarBit1(ack[0], 7);
          int[] ackComControle = adicionarControleDeErro(ack, 1);
          CamadaFisicaHost2.camadaFisicaTransmissoraAck(ackComControle);

        } //fim do if
      } //fim do if



    } //fim do if



    if (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
        .size() == CamadaEnlaceDadosHost2.pacotesRecebidos.size()) {
      try {
        CamadaEnlaceDadosHost2.fim.acquire();
      } catch (InterruptedException e) {

      } // fim do try/catch

      List<Map.Entry<Integer, ArrayList<Integer>>> entryList =
          new ArrayList<>(CamadaEnlaceDadosHost2.pacotesRecebidos.entrySet());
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



      CamadaEnlaceDadosHost2.pacotesRecebidos = new HashMap<>();
      JanelaDeslizante1Bit.reset();


      if (CamadaEnlaceDadosHost2.ocorreuErroGeral == true && erro == false) {
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n" + "Erro nao detectado pelo controle de erro");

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
        return null;
      } else if (erro == true) {
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n" + "Erro na transmissao");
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
        return null;
      } //fim do if

      return quadroResultadoFluxo;


    } //fim do if
    return null;
  } // fim do metodo removerControleDeFluxoJanelaDeslizante1Bit

  /* ***************************************************************
  * Metodo: removerControleDeFluxoJanelaDeslizanteGoBackN
  * Funcao: Metodo que implementa o controle de fluxo do protocolo de janela deslizante go-back-n
  * Parametros: int[] fluxo
  * Retorno: int[]
  *************************************************************** */
  private int[] removerControleDeFluxoJanelaDeslizanteGoBackN(int[] fluxo) {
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



    for (int i = 0; i < fluxo.length; i++) {
      for (int j = posicoes.get(i); j >= 0; j--) {
        int bitLido = ManipularBits.lerBit(fluxo[i], j);
        quadros.add(bitLido);
      } // fim do for
    } // fim do for

    while (quadros.size() != tamanho) {
      quadros.remove(quadros.size() - 1);
    } // fim do while



    ArrayList<Integer> seqNumBinario = new ArrayList<Integer>();
    for (int i = 0; i < CamadaEnlaceDadosHost1.tamanhoDaSequencia; i++) {
      seqNumBinario.add(quadros.get(quadros.size() - 1));
      quadros.remove(quadros.size() - 1);
    } //fim do for
    Collections.reverse(seqNumBinario);
    int seqNum = CamadaEnlaceDadosHost2.arrayListDeBitsParaInt(seqNumBinario);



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

    boolean erroQuadro = CamadaEnlaceDadosHost2
        .camadaEnlaceDadosReceptoraControleDeErroQuadroUnico(quadroParaVerErro);



    if (JanelaDeslizanteGoBackN.numeroDeSequenciaEstaNaJanela(seqNum)
        && !CamadaEnlaceDadosHost2.pacotesRecebidos.containsKey(seqNum)) {

      if (erroQuadro) {
        if (AnimacaoFluxoDeBits.ocorreuErro == true) {
          CamadaEnlaceDadosHost2.ocorreuErroGeral = true;

          Platform.runLater(() -> {
            Principal.areaDeTextoHost2
                .appendText("\n" + "O quadro recebido possui erro e nao foi detectado.");
          }); // fim do runLater
        } else {
          Platform.runLater(() -> {
            Principal.areaDeTextoHost2.appendText("\n" + "O quadro recebido nao possui erro.");
          }); // fim do runLater
        } //fim do if


        CamadaEnlaceDadosHost2.pacotesRecebidos.put(seqNum, quadros);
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

        int[] ackComControle =
            adicionarControleDeErro(ack, CamadaEnlaceDadosHost1.tamanhoDaSequencia);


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
        if (CamadaEnlaceDadosHost2.pacotesRecebidos.containsKey(seqNum)) {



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

          int[] ackComControle =
              adicionarControleDeErro(ack, CamadaEnlaceDadosHost1.tamanhoDaSequencia);


          CamadaFisicaHost2.camadaFisicaTransmissoraAck(ackComControle);



        } //fim do if
      } else {
        CamadaEnlaceDadosHost1.ackChecando = true;

      } //fim do if
    } //fim do if



    if (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
        .size() == CamadaEnlaceDadosHost2.pacotesRecebidos.size()) {
      try {
        CamadaEnlaceDadosHost2.fim.acquire();
      } catch (InterruptedException e) {

      } // fim do try/catch

      List<Map.Entry<Integer, ArrayList<Integer>>> entryList =
          new ArrayList<>(CamadaEnlaceDadosHost2.pacotesRecebidos.entrySet());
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



      if (CamadaEnlaceDadosHost2.ocorreuErroGeral == true && erro == false) {
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n" + "Erro nao detectado pelo controle de erro");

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
        return null;
      } else if (erro == true) {
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n" + "Erro na transmissao");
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
        return null;
      } //fim do if
      return quadroResultadoFluxo;

    } //fim do if
    return null;
  } // fim do metodo removerControleDeFluxoJanelaDeslizanteGoBackN

  private int[] removerControleDeFluxoJanelaDeslizanteComRetransmissaoSeletiva(int[] fluxo) {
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
    }
    posicoes.add((tamanhoBytes * 8) - 1);



    for (int i = 0; i < fluxo.length; i++) {
      for (int j = posicoes.get(i); j >= 0; j--) {
        int bitLido = ManipularBits.lerBit(fluxo[i], j);
        quadros.add(bitLido);
      } // fim do for
    } // fim do for

    while (quadros.size() != tamanho) {
      quadros.remove(quadros.size() - 1);
    }



    ArrayList<Integer> seqNumBinario = new ArrayList<Integer>();
    for (int i = 0; i < CamadaEnlaceDadosHost1.tamanhoDaSequencia; i++) {
      seqNumBinario.add(quadros.get(quadros.size() - 1));
      quadros.remove(quadros.size() - 1);
    }
    Collections.reverse(seqNumBinario);
    int seqNum = CamadaEnlaceDadosHost2.arrayListDeBitsParaInt(seqNumBinario);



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

    boolean erroQuadro = CamadaEnlaceDadosHost2
        .camadaEnlaceDadosReceptoraControleDeErroQuadroUnico(quadroParaVerErro);



    if (JanelaDeslizanteRetransmissaoSeletiva.numeroDeSequenciaEstaNaJanela(seqNum)
        && !CamadaEnlaceDadosHost2.pacotesRecebidos.containsKey(seqNum)) {

      if (erroQuadro) {
        if (AnimacaoFluxoDeBits.ocorreuErro == true) {
          CamadaEnlaceDadosHost2.ocorreuErroGeral = true;

          Platform.runLater(() -> {
            Principal.areaDeTextoHost2
                .appendText("\n" + "O quadro recebido possui erro e nao foi detectado.");
          }); // fim do runLater
        } else {
          Platform.runLater(() -> {
            Principal.areaDeTextoHost2.appendText("\n" + "O quadro recebido nao possui erro.");
          }); // fim do runLater
        }


        CamadaEnlaceDadosHost2.pacotesRecebidos.put(seqNum, quadros);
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
        }
        posicoes.add((tamanhoBytes * 8) - 1);

        checar = (posicoes.get(ack.length - 1) + 1) / 8;
        if (checar != 4 && k >= 7) {
          ack[ack.length - 1] =
              ManipularBits.deslocarParaDireita(ack[ack.length - 1], 32 - checar * 8);
        } //fim do if

        try {
          Thread.sleep(10000);
        } catch (InterruptedException e) {


        }

        MeioDeComunicacao.controleDoMeio.acquireUninterruptibly();
        CamadaEnlaceDadosHost1.ackChecando = true;

        int[] ackComControle =
            adicionarControleDeErro(ack, CamadaEnlaceDadosHost1.tamanhoDaSequencia + 1);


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
          }
          posicoes.add((tamanhoBytes * 8) - 1);

          checar = (posicoes.get(ack.length - 1) + 1) / 8;
          if (checar != 4 && k >= 7) {
            ack[ack.length - 1] =
                ManipularBits.deslocarParaDireita(ack[ack.length - 1], 32 - checar * 8);
          } //fim do if

          try {
            Thread.sleep(10000);
          } catch (InterruptedException e) {


          }

          MeioDeComunicacao.controleDoMeio.acquireUninterruptibly();
          CamadaEnlaceDadosHost1.ackChecando = true;

          int[] ackComControle =
              adicionarControleDeErro(ack, CamadaEnlaceDadosHost1.tamanhoDaSequencia + 1);


          CamadaFisicaHost2.camadaFisicaTransmissoraAck(ackComControle);


        }

        if (AnimacaoFluxoDeBits.ocorreuErro == true) {

          Platform.runLater(() -> {
            Principal.areaDeTextoHost2
                .appendText("\n" + "O quadro recebido possui erro e foi detectado.");
          }); // fim do runLater
        }
      }
    } else {


      if (erroQuadro) {
        if (CamadaEnlaceDadosHost2.pacotesRecebidos.containsKey(seqNum)) {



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
          }
          posicoes.add((tamanhoBytes * 8) - 1);

          checar = (posicoes.get(ack.length - 1) + 1) / 8;
          if (checar != 4 && k >= 7) {
            ack[ack.length - 1] =
                ManipularBits.deslocarParaDireita(ack[ack.length - 1], 32 - checar * 8);
          } //fim do if

          try {
            Thread.sleep(10000);
          } catch (InterruptedException e) {


          }

          MeioDeComunicacao.controleDoMeio.acquireUninterruptibly();
          CamadaEnlaceDadosHost1.ackChecando = true;

          int[] ackComControle =
              adicionarControleDeErro(ack, CamadaEnlaceDadosHost1.tamanhoDaSequencia + 1);


          CamadaFisicaHost2.camadaFisicaTransmissoraAck(ackComControle);



        }
      } else {
        CamadaEnlaceDadosHost1.ackChecando = true;

      }
    }



    if (CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia
        .size() == CamadaEnlaceDadosHost2.pacotesRecebidos.size()) {
      try {
        CamadaEnlaceDadosHost2.fim.acquire();
      } catch (InterruptedException e) {

      }

      List<Map.Entry<Integer, ArrayList<Integer>>> entryList =
          new ArrayList<>(CamadaEnlaceDadosHost2.pacotesRecebidos.entrySet());
      Collections.sort(entryList, Comparator.comparing(Map.Entry::getKey));
      ArrayList<Integer> result = new ArrayList<>();
      // Iterar sobre a lista ordenada e adicionar os valores ao ArrayList resultante
      for (Map.Entry<Integer, ArrayList<Integer>> entry : entryList) {
        result.addAll(entry.getValue());
      }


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
      }
      posicoes.add((tamanhoBytes * 8) - 1);



      checar = (posicoes.get(quadroResultadoFluxo.length - 1) + 1) / 8;
      if (checar != 4 && k >= 7) {
        quadroResultadoFluxo[quadroResultadoFluxo.length - 1] = ManipularBits.deslocarParaDireita(
            quadroResultadoFluxo[quadroResultadoFluxo.length - 1], 32 - checar * 8);
      } //fim do if



      if (CamadaEnlaceDadosHost2.ocorreuErroGeral == true && erro == false) {
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n" + "Erro nao detectado pelo controle de erro");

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
        return null;
      } else if (erro == true) {
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n" + "Erro na transmissao");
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
        return null;
      }
      return quadroResultadoFluxo;

    } //fim do if
    return null;
  }

  /* ***************************************************************
  * Metodo: decodificacaoManchesterDiferencial
  * Funcao: Metodo que decodifica o fluxo bruto de bits em manchester diferencial
  * Parametros: int[] fluxo
  * Retorno: int[]
  *************************************************************** */
  private void decodificacaoManchesterDiferencial(int[] fluxo) {

    if (CamadaEnlaceDadosHost2.tipoDeEnquadramento == 3) {
      int[] quadroControleDeFluxo = removerControleDeFluxo(fluxo);

      if (quadroControleDeFluxo == null) {
        return;
      }

      erro = false;
      int[] quadroControle = removerControleDeErro(quadroControleDeFluxo);
      // if (erro || AnimacaoFluxoDeBits.ocorreuErro == true) {
      //   //!return null;
      // } //fim do if

      if (erro == true) {
        Principal.areaDeTextoHost2.appendText("\n" + "Erro na transmissao" + "\n");
      } else if (erro == false && CamadaEnlaceDadosHost2.ocorreuErroGeral == true) {
        Principal.areaDeTextoHost2
            .appendText("\n" + "Erro nao detectado pelo controle de erro" + "\n");
      }

      int[] quadroDesenquadrado = removerFlagViolacaoDaCamadaFisica(quadroControle);
      fluxo = new int[quadroDesenquadrado.length];
      fluxo = quadroDesenquadrado;

      Platform.runLater(() -> {
        Principal.areaDeTextoHost2
            .appendText("\n\n" + "Desenquadramento: Violacao da Camada Fisica" + "\n");
      }); // fim do runLater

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
    } // fim do if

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

    for (int i = 0; i < quadro.length; i++) {
      int num = quadro[i];
      int posicao = i;
      try {
        Thread.sleep(20);
      } catch (InterruptedException e) {

      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoHost2.appendText(
            "\n" + "quadro" + "[" + posicao + "]" + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for

    if (cedr == null) {
      cedr = new CamadaEnlaceDadosHost2();
    }
    cedr.camadaEnlaceDadosReceptora(quadro);
  } // fim do metodo decodificacaoManchesterDiferencial

  /* ***************************************************************
  * Metodo: removerFlagViolacaoDaCamadaFisica
  * Funcao: Metodo que remove a flag de violacao da camada fisica
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  private int[] removerFlagViolacaoDaCamadaFisica(int[] quadro) {
    int somaBytes = 0;

    for (int i = 0; i < quadro.length; i++) {
      somaBytes += ManipularBits.checarBytesOcupados(quadro[i]);
      somaBytes -= 1;
    } // fim do for

    int tamanho = (int) Math.ceil((double) somaBytes / 4);
    int resto = somaBytes % 4;
    if (resto == 0) {
      resto = 4;
    } // fim do if

    int[] quadroEnquadrado = new int[tamanho];

    int k = 0;
    int pos = 0;
    int bits = 31;

    for (int i = 0; i < quadro.length; i++) {
      for (int j = (ManipularBits.checarBytesOcupados(quadro[i]) * 8) - 1; j >= 1; j = j - 2) {
        if (ManipularBits.lerBit(quadro[i], j) == 1
            && ManipularBits.lerBit(quadro[i], j - 1) == 1) {
          // ignorar -> limitador do frame
        } else if (ManipularBits.lerBit(quadro[i], j) == 1
            && ManipularBits.lerBit(quadro[i], j - 1) == 0) {
          quadroEnquadrado[k] = ManipularBits.adicionarBit1(quadroEnquadrado[k], 0);
          if (pos != bits) {
            quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
          } // fim do if
          pos++;
          if (pos == 32) {
            k++;
            pos = 0;
          } // fim do if

          if (k == quadroEnquadrado.length - 1) {
            bits = (resto * 8) - 1;
          } // fim do if

          quadroEnquadrado[k] = ManipularBits.adicionarBit0(quadroEnquadrado[k], 0);
          if (pos != bits) {
            quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
          } // fim do if
          pos++;
          if (pos == 32) {
            k++;
            pos = 0;
          } // fim do if

          if (k == quadroEnquadrado.length - 1) {
            bits = (resto * 8) - 1;
          } // fim do if

        } else if (ManipularBits.lerBit(quadro[i], j) == 0
            && ManipularBits.lerBit(quadro[i], j - 1) == 1) {
          quadroEnquadrado[k] = ManipularBits.adicionarBit0(quadroEnquadrado[k], 0);
          if (pos != bits) {
            quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
          } // fim do if
          pos++;
          if (pos == 32) {
            k++;
            pos = 0;
          } // fim do if

          if (k == quadroEnquadrado.length - 1) {
            bits = (resto * 8) - 1;
          } // fim do if

          quadroEnquadrado[k] = ManipularBits.adicionarBit1(quadroEnquadrado[k], 0);
          if (pos != bits) {
            quadroEnquadrado[k] = ManipularBits.deslocarParaEsquerda(quadroEnquadrado[k], 1);
          } // fim do if
          pos++;
          if (pos == 32) {
            k++;
            pos = 0;
          } // fim do if

          if (k == quadroEnquadrado.length - 1) {
            bits = (resto * 8) - 1;
          } // fim do if
        } // fim do if
      } // fim do for
    } // fim do for
    return quadroEnquadrado;
  }// fim do metodo removerFlagViolacaoDaCamadaFisica

  /* ***************************************************************
  * Metodo: removerControleDeErro
  * Funcao: Metodo que remove o controle de erro
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public int[] removerControleDeErro(int quadro[]) {
    int[] quadroErro = null;

    switch (CamadaEnlaceDadosHost1.tipoDeControleDeErro) {
      case 0: //bit de paridade par
        quadroErro = removerControleDeErroBitDeParidadePar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n\n" + "Controle de Erro: Bit de Paridade (Par)" + "\n");
        }); // fim do runLater
        break;
      case 1: //bit de paridade impar
        quadroErro = removerControleDeErroBitDeParidadeImpar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
              .appendText("\n\n" + "Controle de Erro: Bit de Paridade (Impar)" + "\n");
        }); // fim do runLater
        break;
      case 2: //CRC
        quadroErro = removerControleDeErroCRC(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2.appendText("\n\n" + "Controle de Erro: CRC" + "\n");
        }); // fim do runLater
        break;
      case 3: //codigo de hamming
        quadroErro = removerControleDeErroCodigoDeHamming(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost2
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
        Principal.areaDeTextoHost2.appendText("\n" + "Quadro sem o Controle de Erro" + "[" + posicao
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
  public int[] removerControleDeErroBitDeParidadeImpar(int quadro[]) {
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
  public int[] removerControleDeErroCRC(int quadro[]) {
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
      if (x < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.size()) {
        if (i <= CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x)) {
          if (i < CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x)
              && !((posicao & (posicao - 1)) == 0 && posicao != 0)) {
            quadroSemControleDeErro.add(quadros.get(i));
          } // fim do if

          posicao++;

          if (i != CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x)) { // ESSE IF SEPA NEM FUNCIONA / precisa
            quadroHamming.add(quadros.get(i));
          } // fim do if

          if (i == CamadaEnlaceDadosHost1.posicaoFimDeQuadroCopia.get(x) - 1) {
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
  * Metodo: camadaFisicaTransmissoraAck
  * Funcao: Metodo que simula a camada fisica transmissora
  * Parametros: int[] quadro
  * Retorno: void
  *************************************************************** */
  public static void camadaFisicaTransmissoraAck(int[] quadro) {
    StringBuilder asciiArte = new StringBuilder();
    asciiArte.append("┏┓        ┓    ┏┓•   •     ┏┳┓          •        \n");
    asciiArte.append("┃ ┏┓┏┳┓┏┓┏┫┏┓  ┣ ┓ ┏ ┓┏┏┓   ┃ ┏┓┏┓┏┓┏┏┳┓┓┏┏┏┓┏┓┏┓\n");
    asciiArte.append("┗┛┗┻┛┗┗┗┻┗┻┗┻  ┻ ┗ ┛ ┗┗┗┻   ┻ ┛ ┗┻┛┗┛┛┗┗┗┛┛┗┛┛ ┗┻\n");

    Platform.runLater(() -> {
      Principal.areaDeTextoHost2.appendText("\n\n" + asciiArte.toString());
    }); // fim do runLater

    int quociente = quadro.length / 4;
    int resto = quadro.length % 4;

    if (resto != 0) {
      quociente++;
    } // fim do if

    int[] fluxoBrutoDeBits = new int[quociente]; // Cria um vetor de inteiros com o tamanho do quociente
    Arrays.fill(fluxoBrutoDeBits, 0); // Preenche o vetor com zeros

    switch (CamadaFisicaHost1.tipoDeCodificacao) {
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


    MeioDeComunicacao.meioDeComunicacaoAck(fluxoBrutoDeBits);

  } // fim do metodo camadaFisicaTransmissora

  /* ***************************************************************
  * Metodo: codificacaoBinaria
  * Funcao: Metodo que codifica o quadro em binario
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  private static int[] codificacaoBinaria(int[] quadro) {

    Platform.runLater(() -> {
      Principal.areaDeTextoHost2.appendText("\n" + "Codificacao: Binaria" + "\n");
    }); // fim do runLater

    for (int i = 0; i < quadro.length; i++) {
      int num = quadro[i];
      int posicao = i;
      try {
        Thread.sleep(20);
      } catch (InterruptedException e) {

      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoHost2.appendText("\n" + "Fluxo bruto de bits" + "[" + posicao + "]"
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
  private static int[] codificacaoManchester(int[] quadro) {
    int[] fluxo;

    int contador = 0;
    int indice = 0;
    int posicaoDoByte = 0;

    int tamanho = 0;


    tamanho = CamadaEnlaceDadosHost2.ackPosicao.get(CamadaEnlaceDadosHost2.ackPosicao.size() - 1);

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
      Principal.areaDeTextoHost2.appendText("\n" + "Codificacao: Manchester" + "\n");
    }); // fim do runLater

    for (int i = 0; i < fluxo.length; i++) {
      int num = fluxo[i];
      int posicao = i;
      try {
        Thread.sleep(20);
      } catch (InterruptedException e) {

      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoHost2.appendText("\n" + "Fluxo bruto de bits" + "[" + posicao + "]"
            + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for


    return fluxo;

  } // fim do metodo codificacaoManchester

  /* ***************************************************************
  * Metodo: codificacaoManchesterDiferencial
  * Funcao: Metodo que codifica o quadro em manchester diferencial
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  private static int[] codificacaoManchesterDiferencial(int[] quadro) {
    int[] fluxo;

    int tamanho = 0;


    tamanho = CamadaEnlaceDadosHost2.ackPosicao.get(CamadaEnlaceDadosHost2.ackPosicao.size() - 1);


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
      Principal.areaDeTextoHost2.appendText("\n" + "Codificacao: Manchester Diferencial" + "\n");
    }); // fim do runLater

    for (int i = 0; i < fluxo.length; i++) {
      int num = fluxo[i];
      int posicao = i;
      try {
        Thread.sleep(20);
      } catch (InterruptedException e) {

      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoHost2.appendText("\n" + "Fluxo bruto de bits" + "[" + posicao + "]"
            + ": " + ManipularBits.mostrarBits(num));
      }); // fim do runLater
    } // fim do for


    return fluxo;

  } // fim do metodo codificacaoManchesterDiferencial

  /* ***************************************************************
  * Metodo: adicionarControleDeErro
  * Funcao: Metodo que adiciona o controle de erro
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public static int[] adicionarControleDeErro(int quadro[], int size) {
    int[] quadroErro = null;
    switch (CamadaEnlaceDadosHost1.tipoDeControleDeErro) {
      case 0: //bit de paridade par
        quadroErro = adicionarControleDeErroBitParidadePar(quadro, size);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n\n" + "Controle de Erro Ack: Bit de Paridade (Par)" + "\n");
        }); // fim do runLater
        break;
      case 1: //bit de paridade impar
        quadroErro = adicionarControleDeErroBitParidadeImpar(quadro, size);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1
              .appendText("\n\n" + "Controle de Erro Ack: Bit de Paridade (Impar)" + "\n");
        }); // fim do runLater
        break;
      case 2: //CRC
        quadroErro = adicionarControleDeErroCRC(quadro, size);
        Platform.runLater(() -> {
          Principal.areaDeTextoHost1.appendText("\n\n" + "Controle de Erro Ack: CRC" + "\n");
        }); // fim do runLater
        break;
      case 3: //codigo de Hamming
        quadroErro = adicionarControleDeErroCodigoDeHamming(quadro, size);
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
  public static int[] adicionarControleDeErroBitParidadePar(int quadro[], int size) {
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

    CamadaEnlaceDadosHost2.ackPosicao = posicaoQuadros;

    return quadroControleDeErro;
  }// fim do metodo adicionarControleDeErroBitParidadePar

  /* ***************************************************************
  * Metodo: adicionarControleDeErroBitParidadeImpar
  * Funcao: Metodo que adiciona o controle de erro bit paridade impar
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public static int[] adicionarControleDeErroBitParidadeImpar(int quadro[], int size) {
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

    CamadaEnlaceDadosHost2.ackPosicao = posicaoQuadros;

    return quadroControleDeErro;
  } // fim do metodo adicionarControleDeErroBitParidadeImpar

  /* ***************************************************************
  * Metodo: adicionarControleDeErroCRC
  * Funcao: Metodo que adiciona o controle de erro CRC
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public static int[] adicionarControleDeErroCRC(int quadro[], int size) {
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
            String resto =
                CamadaEnlaceDadosHost1.encontrarResto(Polinomio, quadroString.toString());
            CamadaEnlaceDadosHost1.sobrepor(quadroString, resto);
            CamadaEnlaceDadosHost1.adicionarNumeros(quadroString, quadros);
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

    CamadaEnlaceDadosHost2.ackPosicao = posicaoQuadros;

    return quadroControleDeErro;
  }// fim do metodo adicionarControleDeErroCRC

  /* ***************************************************************
  * Metodo: adicionarControleDeErroCodigoDeHamming
  * Funcao: Metodo que adiciona o controle de erro codigo de hamming
  * Parametros: int[] quadro
  * Retorno: int[]
  *************************************************************** */
  public static int[] adicionarControleDeErroCodigoDeHamming(int quadro[], int size) {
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

    CamadaEnlaceDadosHost2.ackPosicao = posicaoQuadros;
    return quadroControleDeErro;
  } // fim do metodo adicionarControleDeErroCodigoDeHamming
} // fim da classe CamadaFisicaHost2
