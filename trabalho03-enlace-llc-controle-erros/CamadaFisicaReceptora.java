/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 25/05/2024
* Nome.............: CamadaFisicaReceptora.java
* Funcao...........: Classe que simula a camada fisica receptora.
*************************************************************** */

import java.util.ArrayList;
import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class CamadaFisicaReceptora extends Thread {
  private CamadaEnlaceDadosReceptora cedr;
  private int[] fluxoBrutoDeBits;
  static boolean erro = false;
  static int tipoDeDecodificacao = 0;

  /* ***************************************************************
  * Metodo: run
  * Funcao: Metodo que inicia a thread
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public void run() {
    erro = false;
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

    if (quadro != null) {
      for (int i = 0; i < quadro.length; i++) {
        int num = quadro[i];
        int posicao = i;
        try {
          Thread.sleep(20);
        } catch (InterruptedException e) {
          e.printStackTrace();
        } // fim do try/catch
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber.appendText(
              "\n" + "quadro" + "[" + posicao + "]" + ": " + ManipularBits.mostrarBits(num));
        }); // fim do runLater
      } // fim do for
    } else {
      if (AnimacaoFluxoDeBits.ocorreuErro == true && erro == false) {
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber
              .appendText("\n" + "Erro nao detectado pelo controle de erro");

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
      } else if (erro == true) {
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber.appendText("\n" + "Erro na transmissao");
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
      } //fim do if
    } //fim do if

    // Instancia a classe CamadaDeAplicacaoReceptora e passa o quadro como parametro
    cedr = new CamadaEnlaceDadosReceptora();
    cedr.camadaEnlaceDadosReceptora(quadro);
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
      Principal.areaDeTextoReceber.appendText("\n");
    }); // fim do runLater

    for (int i = 0; i < fluxoBrutoDeBits.length; i++) {
      int num = fluxoBrutoDeBits[i];
      int posicao = i;
      try {
        Thread.sleep(20);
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
    if (CamadaEnlaceDadosReceptora.tipoDeEnquadramento == 3) {
      int[] quadroControle = removerControleDeErro(fluxo);
      if (erro || AnimacaoFluxoDeBits.ocorreuErro == true) {
        return null;
      } //fim do if
      int[] quadroDesenquadrado = removerFlagViolacaoDaCamadaFisica(quadroControle);
      fluxo = new int[quadroDesenquadrado.length];
      fluxo = quadroDesenquadrado;

      Platform.runLater(() -> {
        Principal.areaDeTextoReceber
            .appendText("\n\n" + "Desenquadramento: Violacao da Camada Fisica" + "\n");
      }); // fim do runLater

      for (int i = 0; i < quadroDesenquadrado.length; i++) {
        int num = quadroDesenquadrado[i];
        int posicao = i;
        try {
          Thread.sleep(20);
        } catch (InterruptedException e) {
          e.printStackTrace();
        } // fim do try/catch
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber.appendText("\n" + "Quadro Desenquadrado" + "[" + posicao
              + "]" + ": " + ManipularBits.mostrarBits(num));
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

    return quadro;

  } // fim do metodo decodificacaoManchester

  /* ***************************************************************
  * Metodo: decodificacaoManchesterDiferencial
  * Funcao: Metodo que decodifica o fluxo bruto de bits em manchester diferencial
  * Parametros: int[] fluxo
  * Retorno: int[]
  *************************************************************** */
  private int[] decodificacaoManchesterDiferencial(int[] fluxo) {

    if (CamadaEnlaceDadosReceptora.tipoDeEnquadramento == 3) {
      int[] quadroControle = removerControleDeErro(fluxo);
      if (erro || AnimacaoFluxoDeBits.ocorreuErro == true) {
        return null;
      } //fim do if
      int[] quadroDesenquadrado = removerFlagViolacaoDaCamadaFisica(quadroControle);
      fluxo = new int[quadroDesenquadrado.length];
      fluxo = quadroDesenquadrado;

      Platform.runLater(() -> {
        Principal.areaDeTextoReceber
            .appendText("\n\n" + "Desenquadramento: Violacao da Camada Fisica" + "\n");
      }); // fim do runLater

      for (int i = 0; i < quadroDesenquadrado.length; i++) {
        int num = quadroDesenquadrado[i];
        int posicao = i;
        try {
          Thread.sleep(20);
        } catch (InterruptedException e) {
          e.printStackTrace();
        } // fim do try/catch
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber.appendText("\n" + "Quadro Desenquadrado" + "[" + posicao
              + "]" + ": " + ManipularBits.mostrarBits(num));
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

    return quadro;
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

    switch (CamadaEnlaceDadosTransmissora.tipoDeControleDeErro) {
      case 0: //bit de paridade par
        quadroErro = removerControleDeErroBitDeParidadePar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber
              .appendText("\n\n" + "Controle de Erro: Bit de Paridade (Par)" + "\n");
        }); // fim do runLater
        break;
      case 1: //bit de paridade impar
        quadroErro = removerControleDeErroBitDeParidadeImpar(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber
              .appendText("\n\n" + "Controle de Erro: Bit de Paridade (Impar)" + "\n");
        }); // fim do runLater
        break;
      case 2: //CRC
        quadroErro = removerControleDeErroCRC(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber.appendText("\n\n" + "Controle de Erro: CRC" + "\n");
        }); // fim do runLater
        break;
      case 3: //codigo de hamming
        quadroErro = removerControleDeErroCodigoDeHamming(quadro);
        Platform.runLater(() -> {
          Principal.areaDeTextoReceber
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
        e.printStackTrace();
      } // fim do try/catch
      Platform.runLater(() -> {
        Principal.areaDeTextoReceber.appendText("\n" + "Quadro sem o Controle de Erro" + "["
            + posicao + "]" + ": " + ManipularBits.mostrarBits(num));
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
      if (x < CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.size()) {
        if (i <= CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(x)) {
          if (i != CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(x)) {
            quadroSemControleDeErro.add(quadros.get(i));
          } else {
          } //fim do if
          if (quadros.get(i) == 1) {
            numerosParidade++;
          } // fim do if

          if (i == CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(x)) {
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
      if (x < CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.size()) {
        if (i <= CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(x)) {
          if (i != CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(x)) {
            quadroSemControleDeErro.add(quadros.get(i));
          } else {
          } //fim do if
          if (quadros.get(i) == 1) {
            numerosParidade++;
          } // fim do if

          if (i == CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(x)) {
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
      if (x < CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.size()) {
        if (i <= CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(x)) {
          if (i < CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(x) - 32) {
            quadroSemControleDeErro.add(quadros.get(i));
          } //fim do if

          if (i != CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(x)) { // ESSE IF SEPA NEM FUNCIONA / precisa
            quadroString.append(quadros.get(i));
          } //fim do if

          if (i == CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(x) - 1) {
            //REALIZAR CALCULO PARA VER SE O RESTO TAH CERTO
            String resto =
                CamadaEnlaceDadosReceptora.encontrarResto(Polinomio, quadroString.toString());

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
      if (x < CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.size()) {
        if (i <= CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(x)) {
          if (i < CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(x)
              && !((posicao & (posicao - 1)) == 0 && posicao != 0)) {
            quadroSemControleDeErro.add(quadros.get(i));
          } // fim do if

          posicao++;

          if (i != CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(x)) { // ESSE IF SEPA NEM FUNCIONA / precisa
            quadroHamming.add(quadros.get(i));
          } // fim do if

          if (i == CamadaEnlaceDadosTransmissora.posicaoFimDeQuadro.get(x) - 1) {
            //REALIZAR CALCULO PARA VER SE O RESTO TAH CERTO

            ArrayList<ArrayList<Integer>> resultadoK =
                CamadaEnlaceDadosReceptora.calcularPotencias(quadroHamming);
            ArrayList<ArrayList<Integer>> posicoesParidade =
                CamadaEnlaceDadosReceptora.criarArrayListDePosicoes(resultadoK);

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
} // fim da classe CamadaFisicaReceptora
