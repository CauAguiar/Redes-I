/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 05/05/2024
* Nome.............: Principal.java
* Funcao...........: Classe que inicia a aplicacao.
*************************************************************** */

import java.util.ArrayList;

import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class Principal extends Application {
  static Pane raiz; // painel principal
  static TextArea areaDeTextoEnviar = new TextArea(); // area de texto para enviar
  static TextArea areaDeTextoReceber = new TextArea(); // area de texto para receber
  static TextField entradaDeTexto; // campo de texto para digitar a mensagem
  static ArrayList<HBox> baloesDeTexto = new ArrayList<HBox>(); // baloes de texto
  static Font fonteCustomizada; // fonte customizada
  static int escolhaTemporaria = 0; // escolha temporaria (select)
  static int enquadramentoTemporario = 0; // enquadramento temporario (select)

  /* ***************************************************************
  * Metodo: start
  * Funcao: metodo que inicia a aplicacao
  * Parametros: estagioPrimario (Stage)
  * Retorno: void
  *************************************************************** */
  @Override
  public void start(Stage estagioPrimario) {
    estagioPrimario.setTitle("Whatsapp Web");

    raiz = new Pane();
    raiz.setFocusTraversable(true);

    // Plano de fundo da aplicacao
    Image planoDeFundo = new Image("/img/WhatsApp Image 2024-03-16 at 22.20.34.png");
    BackgroundImage planoDeFundoImg = new BackgroundImage(planoDeFundo, BackgroundRepeat.NO_REPEAT,
        BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, new BackgroundSize(BackgroundSize.AUTO,
        BackgroundSize.AUTO, false, false, false, true));

    raiz.setBackground(new Background(planoDeFundoImg));

    Scene cena = new Scene(raiz, 1200, 700);
    estagioPrimario.setScene(cena);
    estagioPrimario.setResizable(false);

    estagioPrimario.show();

    // Fonte Helvetica
    fonteCustomizada = Font.loadFont(getClass().getResourceAsStream("/img/Helvetica.ttf"), 15);

    Label rotuloDaMensagem =
        new Label("Digite o que a imagem que deseja pesquisar no campo de busca.");

    rotuloDaMensagem.setFont(fonteCustomizada);

    StackPane painelDaMensagem = new StackPane(rotuloDaMensagem);
    painelDaMensagem.setPadding(new Insets(10));

    painelDaMensagem.setBackground(
        new Background(new BackgroundFill(Color.WHITE, new CornerRadii(10), Insets.EMPTY)));

    painelDaMensagem.setMaxHeight(50);

    // Triangulo do balao
    Polygon triangulo = new Polygon();
    triangulo.getPoints().addAll(0.0, 10.0, -20.0, -10.0, 0.0, -10.0);
    triangulo.setFill(Color.WHITE);
    StackPane.setAlignment(triangulo, Pos.CENTER_LEFT);
    triangulo.setTranslateX(-10);
    triangulo.setTranslateY(-10);

    StackPane painelDoBalao = new StackPane();
    painelDoBalao.getChildren().addAll(painelDaMensagem, triangulo);

    HBox caixaDeBalao = new HBox(painelDoBalao);
    caixaDeBalao.setPadding(new Insets(10));

    caixaDeBalao.setMinWidth(100);

    caixaDeBalao.setTranslateX(500);
    caixaDeBalao.setTranslateY(130);

    baloesDeTexto.add(caixaDeBalao);

    raiz.getChildren().add(caixaDeBalao);

    Label rotuloDaMensagem2 = new Label("Tudo bem? Seja bem-vindo!");
    rotuloDaMensagem2.setFont(fonteCustomizada);

    StackPane painelDaMensagem2 = new StackPane(rotuloDaMensagem2);
    painelDaMensagem2.setPadding(new Insets(10));

    painelDaMensagem2.setBackground(
        new Background(new BackgroundFill(Color.WHITE, new CornerRadii(10), Insets.EMPTY)));
    painelDaMensagem2.setMaxHeight(50);

    // Triangulo do balao
    Polygon triangulo2 = new Polygon();
    triangulo2.getPoints().addAll(0.0, 10.0, -20.0, -10.0, 0.0, -10.0);
    triangulo2.setFill(Color.WHITE);
    StackPane.setAlignment(triangulo2, Pos.CENTER_LEFT);
    triangulo2.setTranslateX(-10);
    triangulo2.setTranslateY(-10);

    StackPane painelDoBalao2 = new StackPane();
    painelDoBalao2.getChildren().addAll(painelDaMensagem2, triangulo2);

    HBox caixaDeBalao2 = new HBox(painelDoBalao2);
    caixaDeBalao2.setPadding(new Insets(10));

    caixaDeBalao2.setMinWidth(100);

    caixaDeBalao2.setTranslateX(500);
    caixaDeBalao2.setTranslateY(70);

    baloesDeTexto.add(caixaDeBalao2);

    raiz.getChildren().add(caixaDeBalao2);

    Label rotuloDaMensagem3 =
        new Label("Para melhores resultados, recomenda-se digitar apenas 1 palavra-chave.");
    rotuloDaMensagem3.setFont(fonteCustomizada);

    StackPane painelDaMensagem3 = new StackPane(rotuloDaMensagem3);
    painelDaMensagem3.setPadding(new Insets(10));

    painelDaMensagem3.setBackground(
        new Background(new BackgroundFill(Color.WHITE, new CornerRadii(10), Insets.EMPTY)));
    painelDaMensagem3.setMaxHeight(50);

    // Triangulo do balao
    Polygon triangulo3 = new Polygon();
    triangulo3.getPoints().addAll(0.0, 10.0, -20.0, -10.0, 0.0, -10.0);
    triangulo3.setFill(Color.WHITE);
    StackPane.setAlignment(triangulo3, Pos.CENTER_LEFT);
    triangulo3.setTranslateX(-10);
    triangulo3.setTranslateY(-10);

    StackPane painelDoBalao3 = new StackPane();
    painelDoBalao3.getChildren().addAll(painelDaMensagem3, triangulo3);

    HBox caixaDeBalao3 = new HBox(painelDoBalao3);
    caixaDeBalao3.setPadding(new Insets(10));

    caixaDeBalao3.setMinWidth(100);

    caixaDeBalao3.setTranslateX(500);
    caixaDeBalao3.setTranslateY(190);

    baloesDeTexto.add(caixaDeBalao3);
    raiz.getChildren().add(caixaDeBalao3);

    // Botao de enviar
    Image imagem = new Image("/img/WhatsApp Image 2024-03-16 at 21.29.10.jpeg");
    ImageView enviar = new ImageView(imagem);
    enviar.setTranslateX(1150);
    enviar.setTranslateY(650);
    enviar.setVisible(false);
    enviar.setCursor(javafx.scene.Cursor.HAND);

    // Imagem para sobrepor perfil
    Image perfilSobrepor = new Image("/img/Screenshot from 2024-03-21 16-02-12.png");
    ImageView perfil = new ImageView(perfilSobrepor);
    perfil.setTranslateX(484);
    perfil.setTranslateY(-2);
    perfil.setTranslateZ(10.0);
    perfil.toFront();
    raiz.getChildren().add(perfil);

    raiz.getChildren().add(enviar);

    entradaDeTexto = new TextField();
    entradaDeTexto.setPrefWidth(550);
    entradaDeTexto.setTranslateX(590);
    entradaDeTexto.setTranslateY(655);
    entradaDeTexto.setStyle("-fx-background-color: transparent; -fx-text-inner-color: black;");
    entradaDeTexto.setFont(fonteCustomizada);
    entradaDeTexto.setPromptText("Digite uma mensagem");
    raiz.requestFocus();
    raiz.getChildren().add(entradaDeTexto);

    // Limitar o tamanho do texto de entrada
    entradaDeTexto.setTextFormatter(new TextFormatter<String>(
        change -> change.getControlNewText().length() <= 65 ? change : null));

    // Painel para colocar opcoes de escolha de codificacao 
    Pane escolha = new Pane();
    escolha.setTranslateX(610);
    escolha.setTranslateY(205);
    escolha.setPrefWidth(460);
    escolha.setPrefHeight(313);

    Pane enquadramento = new Pane();
    enquadramento.setTranslateX(610);
    enquadramento.setTranslateY(205);
    enquadramento.setPrefWidth(460);
    enquadramento.setPrefHeight(313);

    // Imagem de fundo para a escolha de codificacao
    Image imagemEscolha = new Image("/img/telinha.png");
    BackgroundImage planoDeFundoImagemEscolha = new BackgroundImage(imagemEscolha,
        BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER,
        new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true));

    escolha.setBackground(new Background(planoDeFundoImagemEscolha));
    escolha.setVisible(false);
    escolha.setStyle("-fx-effect: dropshadow(three-pass-box, black, 40, 0, -5, 5);");

    // Imagem de fundo para a escolha de codificacao
    Image imagemEnquadramento = new Image("/img/telinhaEnquadramento.png");
    BackgroundImage planoDeFundoImagemEnquadramento = new BackgroundImage(imagemEnquadramento,
        BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER,
        new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true));
    
    enquadramento.setBackground(new Background(planoDeFundoImagemEnquadramento));
    enquadramento.setVisible(false);
    enquadramento.setStyle("-fx-effect: dropshadow(three-pass-box, black, 40, 0, -5, 5);");

    // Barra "branca" para tampar a parte de baixo da tela
    Image imagemBarra = new Image("/img/barra.png");
    ImageView barra = new ImageView(imagemBarra);
    barra.setTranslateX(480);
    barra.setTranslateY(640);
    raiz.getChildren().add(barra);
    barra.setVisible(false);

    // Imagem de flecha para voltar
    Image imagemFlecha = new Image("/img/Camada 4.png");
    ImageView flecha = new ImageView(imagemFlecha);
    flecha.setFitWidth(40);
    flecha.setFitHeight(34.8);
    flecha.setTranslateX(10);
    flecha.setTranslateY(15);
    flecha.setCursor(javafx.scene.Cursor.HAND);
    escolha.getChildren().add(flecha);

    ImageView flecha2 = new ImageView(imagemFlecha);
    flecha2.setFitWidth(40);
    flecha2.setFitHeight(34.8);
    flecha2.setTranslateX(10);
    flecha2.setTranslateY(15);
    flecha2.setCursor(javafx.scene.Cursor.HAND);
    enquadramento.getChildren().add(flecha2);

    // Imagem de botao para enviar
    Image imagemEnviar = new Image("/img/Camada 3.png");
    ImageView enviarImagem = new ImageView(imagemEnviar);
    enviarImagem.setTranslateX(380);
    enviarImagem.setTranslateY(235);
    enviarImagem.setFitWidth(60);
    enviarImagem.setFitHeight(59);
    enviarImagem.setCursor(javafx.scene.Cursor.HAND);
    escolha.getChildren().add(enviarImagem);

    ImageView enviarImagem2 = new ImageView(imagemEnviar);
    enviarImagem2.setTranslateX(380);
    enviarImagem2.setTranslateY(235);
    enviarImagem2.setFitWidth(60);
    enviarImagem2.setFitHeight(59);
    enviarImagem2.setCursor(javafx.scene.Cursor.HAND);
    enquadramento.getChildren().add(enviarImagem2);

    // Imagem de circulo para escolha de codificacao (sem estar escolhida)
    Image imagemCirculoDesligado1 = new Image("/img/Camada 5.png");
    ImageView circuloDesligado1 = new ImageView(imagemCirculoDesligado1);
    circuloDesligado1.setTranslateX(30);
    circuloDesligado1.setTranslateY(97);
    circuloDesligado1.setFitWidth(30);
    circuloDesligado1.setFitHeight(30);
    circuloDesligado1.setCursor(javafx.scene.Cursor.HAND);
    escolha.getChildren().add(circuloDesligado1);
    circuloDesligado1.setVisible(false);

    ImageView circuloDesligado1Enquadramento = new ImageView(imagemCirculoDesligado1);
    circuloDesligado1Enquadramento.setTranslateX(30);
    circuloDesligado1Enquadramento.setTranslateY(95);
    circuloDesligado1Enquadramento.setFitWidth(30);
    circuloDesligado1Enquadramento.setFitHeight(30);
    circuloDesligado1Enquadramento.setCursor(javafx.scene.Cursor.HAND);
    enquadramento.getChildren().add(circuloDesligado1Enquadramento);
    circuloDesligado1Enquadramento.setVisible(false);

    // Imagem de circulo para escolha de codificacao (sem estar escolhida)
    Image imagemCirculoDesligado2 = new Image("/img/Camada 5.png");
    ImageView circuloDesligado2 = new ImageView(imagemCirculoDesligado2);
    circuloDesligado2.setTranslateX(30);
    circuloDesligado2.setTranslateY(157);
    circuloDesligado2.setFitWidth(30);
    circuloDesligado2.setFitHeight(30);
    circuloDesligado2.setCursor(javafx.scene.Cursor.HAND);
    escolha.getChildren().add(circuloDesligado2);

    ImageView circuloDesligado2Enquadramento = new ImageView(imagemCirculoDesligado2);
    circuloDesligado2Enquadramento.setTranslateX(30);
    circuloDesligado2Enquadramento.setTranslateY(133);
    circuloDesligado2Enquadramento.setFitWidth(30);
    circuloDesligado2Enquadramento.setFitHeight(30);
    circuloDesligado2Enquadramento.setCursor(javafx.scene.Cursor.HAND);
    enquadramento.getChildren().add(circuloDesligado2Enquadramento);

    // Imagem de circulo para escolha de codificacao (sem estar escolhida)
    Image imagemCirculoDesligado3 = new Image("/img/Camada 5.png");
    ImageView circuloDesligado3 = new ImageView(imagemCirculoDesligado3);
    circuloDesligado3.setTranslateX(30);
    circuloDesligado3.setTranslateY(219);
    circuloDesligado3.setFitWidth(30);
    circuloDesligado3.setFitHeight(30);
    circuloDesligado3.setCursor(javafx.scene.Cursor.HAND);
    escolha.getChildren().add(circuloDesligado3);

    ImageView circuloDesligado3Enquadramento = new ImageView(imagemCirculoDesligado3);
    circuloDesligado3Enquadramento.setTranslateX(30);
    circuloDesligado3Enquadramento.setTranslateY(176);
    circuloDesligado3Enquadramento.setFitWidth(30);
    circuloDesligado3Enquadramento.setFitHeight(30);
    circuloDesligado3Enquadramento.setCursor(javafx.scene.Cursor.HAND);
    enquadramento.getChildren().add(circuloDesligado3Enquadramento);

    ImageView circuloDesligado4Enquadramento = new ImageView(imagemCirculoDesligado3);
    circuloDesligado4Enquadramento.setTranslateX(30);
    circuloDesligado4Enquadramento.setTranslateY(220);
    circuloDesligado4Enquadramento.setFitWidth(30);
    circuloDesligado4Enquadramento.setFitHeight(30);
    circuloDesligado4Enquadramento.setCursor(javafx.scene.Cursor.HAND);
    enquadramento.getChildren().add(circuloDesligado4Enquadramento);

    // Imagem de circulo para escolha de codificacao (escolhida)
    Image ImagemCirculoLigado1 = new Image("/img/Camada 6.png");
    ImageView circuloLigado1 = new ImageView(ImagemCirculoLigado1);
    circuloLigado1.setTranslateX(30);
    circuloLigado1.setTranslateY(97);
    circuloLigado1.setFitWidth(30);
    circuloLigado1.setFitHeight(30);
    circuloLigado1.setCursor(javafx.scene.Cursor.HAND);
    escolha.getChildren().add(circuloLigado1);

    ImageView circuloLigado1Enquadramento = new ImageView(ImagemCirculoLigado1);
    circuloLigado1Enquadramento.setTranslateX(30);
    circuloLigado1Enquadramento.setTranslateY(95);
    circuloLigado1Enquadramento.setFitWidth(30);
    circuloLigado1Enquadramento.setFitHeight(30);
    circuloLigado1Enquadramento.setCursor(javafx.scene.Cursor.HAND);
    enquadramento.getChildren().add(circuloLigado1Enquadramento);

    // Imagem de circulo para escolha de codificacao (escolhida)
    Image imagemCirculoLigado2 = new Image("/img/Camada 6.png");
    ImageView circuloLigado2 = new ImageView(imagemCirculoLigado2);
    circuloLigado2.setTranslateX(30);
    circuloLigado2.setTranslateY(157);
    circuloLigado2.setFitWidth(30);
    circuloLigado2.setFitHeight(30);
    circuloLigado2.setCursor(javafx.scene.Cursor.HAND);
    escolha.getChildren().add(circuloLigado2);
    circuloLigado2.setVisible(false);

    ImageView circuloLigado2Enquadramento = new ImageView(imagemCirculoLigado2);
    circuloLigado2Enquadramento.setTranslateX(30);
    circuloLigado2Enquadramento.setTranslateY(133);
    circuloLigado2Enquadramento.setFitWidth(30);
    circuloLigado2Enquadramento.setFitHeight(30);
    circuloLigado2Enquadramento.setCursor(javafx.scene.Cursor.HAND);
    enquadramento.getChildren().add(circuloLigado2Enquadramento);
    circuloLigado2Enquadramento.setVisible(false);

    // Imagem de circulo para escolha de codificacao (escolhida)
    Image ImagemCirculoLigado3 = new Image("/img/Camada 6.png");
    ImageView circuloLigado3 = new ImageView(ImagemCirculoLigado3);
    circuloLigado3.setTranslateX(30);
    circuloLigado3.setTranslateY(219);
    circuloLigado3.setFitWidth(30);
    circuloLigado3.setFitHeight(30);
    circuloLigado3.setCursor(javafx.scene.Cursor.HAND);
    escolha.getChildren().add(circuloLigado3);
    circuloLigado3.setVisible(false);

    ImageView circuloLigado3Enquadramento = new ImageView(ImagemCirculoLigado3);
    circuloLigado3Enquadramento.setTranslateX(30);
    circuloLigado3Enquadramento.setTranslateY(176);
    circuloLigado3Enquadramento.setFitWidth(30);
    circuloLigado3Enquadramento.setFitHeight(30);
    circuloLigado3Enquadramento.setCursor(javafx.scene.Cursor.HAND);
    enquadramento.getChildren().add(circuloLigado3Enquadramento);
    circuloLigado3Enquadramento.setVisible(false);

    ImageView circuloLigado4Enquadramento = new ImageView(ImagemCirculoLigado3);
    circuloLigado4Enquadramento.setTranslateX(30);
    circuloLigado4Enquadramento.setTranslateY(220);
    circuloLigado4Enquadramento.setFitWidth(30);
    circuloLigado4Enquadramento.setFitHeight(30);
    circuloLigado4Enquadramento.setCursor(javafx.scene.Cursor.HAND);
    enquadramento.getChildren().add(circuloLigado4Enquadramento);
    circuloLigado4Enquadramento.setVisible(false);

    // Eventos de clique na flecha de voltar
    flecha.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        escolha.setVisible(false);
        barra.setVisible(false);
        circuloDesligado1.fireEvent(new MouseEvent(MouseEvent.MOUSE_CLICKED, 0, 0, 0, 0, null, 0,
            false, false, false, false, false, false, false, false, false, false, null));
        entradaDeTexto.setDisable(false);
      } // fim do handle
    }); // fim do setOnMouseClicked

    flecha2.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        enquadramento.setVisible(false);
        circuloDesligado1Enquadramento.fireEvent(new MouseEvent(MouseEvent.MOUSE_CLICKED, 0, 0, 0, 0, null, 0,
            false, false, false, false, false, false, false, false, false, false, null));
        escolha.setVisible(true);
      } // fim do handle
    }); // fim do setOnMouseClicked

    // Eventos de clique no botao de enviar
    enviarImagem.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        escolha.setVisible(false);
        CamadaFisicaTransmissora.tipoDeCodificacao = escolhaTemporaria;
        CamadaFisicaReceptora.tipoDeDecodificacao = escolhaTemporaria;
        enquadramento.setVisible(true);
      } // fim do handle
    }); // fim do setOnMouseClicked

    // Eventos de clique no botao de enviar
    enviarImagem2.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        enquadramento.setVisible(false);
        CamadaEnlaceDadosTransmissora.tipoDeEnquadramento = enquadramentoTemporario;
        CamadaEnlaceDadosReceptora.tipoDeEnquadramento = enquadramentoTemporario;
        barra.setVisible(false);
        String texto = entradaDeTexto.getText();

        Label rotuloDaMensagem2 = new Label(entradaDeTexto.getText());
        rotuloDaMensagem2.setFont(fonteCustomizada);

        StackPane painelDaMensagem2 = new StackPane(rotuloDaMensagem2);
        painelDaMensagem2.setPadding(new Insets(10));

        painelDaMensagem2.setBackground(new Background(
            new BackgroundFill(Color.rgb(220, 248, 198), new CornerRadii(10), Insets.EMPTY)));

        painelDaMensagem2.setMaxHeight(50);

        Polygon triangulo2 = new Polygon();
        triangulo2.getPoints().addAll(0.0, 10.0, 20.0, -10.0, 0.0, -10.0);
        triangulo2.setFill(Color.rgb(220, 248, 198));
        StackPane.setAlignment(triangulo2, Pos.CENTER_RIGHT);
        triangulo2.setTranslateX(10);
        triangulo2.setTranslateY(-10);

        StackPane painelDoBalao2 = new StackPane();
        painelDoBalao2.getChildren().addAll(painelDaMensagem2, triangulo2);

        HBox caixaDeBalao2 = new HBox(painelDoBalao2);
        caixaDeBalao2.setPadding(new Insets(10));

        caixaDeBalao2.setMinWidth(50);

        raiz.getChildren().add(caixaDeBalao2);
        caixaDeBalao2.toBack();

        caixaDeBalao2.translateXProperty()
            .bind(cena.widthProperty().subtract(caixaDeBalao2.widthProperty().add(20)));

        entradaDeTexto.clear();
        entradaDeTexto.setDisable(true);
        enviar.setVisible(false);

        StringBuilder arteAsciiEnviar = new StringBuilder();
        arteAsciiEnviar.append("              ____            _           \n");
        arteAsciiEnviar.append("             / __/___  _  __ (_)___ _ ____\n");
        arteAsciiEnviar.append("            / _/ / _ \\| |/ // // _ `// __/\n");
        arteAsciiEnviar.append("           /___//_//_/|___//_/ \\_,_//_/   \n");

        areaDeTextoEnviar.setText(arteAsciiEnviar.toString());

        StringBuilder arteAsciiReceber = new StringBuilder();
        arteAsciiReceber.append("           ___                  __           \n");
        arteAsciiReceber.append("          / _ \\ ___  ____ ___  / /  ___  ____\n");
        arteAsciiReceber.append("         / , _// -_)/ __// -_)/ _ \\/ -_)/ __/\n");
        arteAsciiReceber.append("        /_/|_| \\__/ \\__/ \\__//_.__/\\__//_/   \n");

        areaDeTextoReceber.setText(arteAsciiReceber.toString());

        // Fonte Monospaced para a arte ascii sair sem problemas
        Font fonte = Font.font("Monospaced", 14);

        areaDeTextoEnviar.setFont(fonte);
        areaDeTextoReceber.setFont(fonte);

        areaDeTextoEnviar.setStyle(
            "-fx-background-color: transparent; -fx-control-inner-background:#000000; -fx-text-fill: lightgreen;");

        areaDeTextoEnviar.setTranslateX(-5);
        areaDeTextoEnviar.setWrapText(true);
        areaDeTextoEnviar.setPrefWidth(505);
        areaDeTextoEnviar.setPrefHeight(280);
        areaDeTextoEnviar.setEditable(false);

        areaDeTextoReceber.setStyle(
            "-fx-background-color: transparent; -fx-control-inner-background:#000000; -fx-text-fill: lightgreen;");

        areaDeTextoReceber.setTranslateX(-5);
        areaDeTextoReceber.setTranslateY(275);
        areaDeTextoReceber.setWrapText(true);
        areaDeTextoReceber.setPrefWidth(505);
        areaDeTextoReceber.setPrefHeight(290);
        areaDeTextoReceber.setEditable(false);

        // Instanciando a classe de animacao
        new AnimacaoFluxoDeBits();

        if (!raiz.getChildren().contains(areaDeTextoReceber)) {
          raiz.getChildren().add(areaDeTextoReceber);
        } // fim do if

        if (!raiz.getChildren().contains(areaDeTextoEnviar)) {
          raiz.getChildren().add(areaDeTextoEnviar);
        } // fim do if

        caixaDeBalao2.setTranslateY(baloesDeTexto.get(baloesDeTexto.size() - 1).localToScene(0,
            baloesDeTexto.get(baloesDeTexto.size() - 1).getBoundsInLocal().getMaxY()).getY());

        baloesDeTexto.add(caixaDeBalao2);

        // Diminui a posicao dos baloes de texto
        if (baloesDeTexto.get(baloesDeTexto.size() - 1).localToScene(0,baloesDeTexto.get
            (baloesDeTexto.size() - 1).getBoundsInLocal().getMaxY()).getY() > 590) {
          for (HBox hBox : baloesDeTexto) {
            hBox.setTranslateY(hBox.getTranslateY() - 60);
          } // fim do for
        } // fim do if

        // Instanciando a classe de aplicacao transmissora passando o texto digitado
        AplicacaoTransmissora appTransmissora = new AplicacaoTransmissora();
        appTransmissora.aplicacaoTransmissora(texto);
      } // fim do handle
    }); // fim do setOnMouseClicked

    // Eventos de clique nos circulos de escolha de codificacao
    circuloDesligado1.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        escolhaTemporaria = 0;
        circuloLigado1.setVisible(true);
        circuloDesligado1.setVisible(false);
        circuloLigado2.setVisible(false);
        circuloDesligado2.setVisible(true);
        circuloLigado3.setVisible(false);
        circuloDesligado3.setVisible(true);
      } // fim do handle
    }); // fim do setOnMouseClicked

    circuloDesligado1Enquadramento.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        enquadramentoTemporario = 0;
        circuloLigado1Enquadramento.setVisible(true);
        circuloDesligado1Enquadramento.setVisible(false);
        circuloLigado2Enquadramento.setVisible(false);
        circuloDesligado2Enquadramento.setVisible(true);
        circuloLigado3Enquadramento.setVisible(false);
        circuloDesligado3Enquadramento.setVisible(true);
        circuloLigado4Enquadramento.setVisible(false);
        circuloDesligado4Enquadramento.setVisible(true);
      } // fim do handle
    }); // fim do setOnMouseClicked

    // Eventos de clique nos circulos de escolha de codificacao
    circuloDesligado2.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        escolhaTemporaria = 1;
        circuloLigado1.setVisible(false);
        circuloDesligado1.setVisible(true);
        circuloLigado2.setVisible(true);
        circuloDesligado2.setVisible(false);
        circuloLigado3.setVisible(false);
        circuloDesligado3.setVisible(true);
      } // fim do handle
    }); // fim do setOnMouseClicked

    circuloDesligado2Enquadramento.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        enquadramentoTemporario = 1;
        circuloLigado1Enquadramento.setVisible(false);
        circuloDesligado1Enquadramento.setVisible(true);
        circuloLigado2Enquadramento.setVisible(true);
        circuloDesligado2Enquadramento.setVisible(false);
        circuloLigado3Enquadramento.setVisible(false);
        circuloDesligado3Enquadramento.setVisible(true);
        circuloLigado4Enquadramento.setVisible(false);
        circuloDesligado4Enquadramento.setVisible(true);
      } // fim do handle
    }); // fim do setOnMouseClicked

    // Eventos de clique nos circulos de escolha de codificacao
    circuloDesligado3.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        escolhaTemporaria = 2;
        circuloLigado1.setVisible(false);
        circuloDesligado1.setVisible(true);
        circuloLigado2.setVisible(false);
        circuloDesligado2.setVisible(true);
        circuloLigado3.setVisible(true);
        circuloDesligado3.setVisible(false);
      } // fim do handle
    }); // fim do setOnMouseClicked

    circuloDesligado3Enquadramento.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        enquadramentoTemporario = 2;
        circuloLigado1Enquadramento.setVisible(false);
        circuloDesligado1Enquadramento.setVisible(true);
        circuloLigado2Enquadramento.setVisible(false);
        circuloDesligado2Enquadramento.setVisible(true);
        circuloLigado3Enquadramento.setVisible(true);
        circuloDesligado3Enquadramento.setVisible(false);
        circuloLigado4Enquadramento.setVisible(false);
        circuloDesligado4Enquadramento.setVisible(true);
      } // fim do handle
    }); // fim do setOnMouseClicked

    circuloDesligado4Enquadramento.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        enquadramentoTemporario = 3;
        circuloLigado1Enquadramento.setVisible(false);
        circuloDesligado1Enquadramento.setVisible(true);
        circuloLigado2Enquadramento.setVisible(false);
        circuloDesligado2Enquadramento.setVisible(true);
        circuloLigado3Enquadramento.setVisible(false);
        circuloDesligado3Enquadramento.setVisible(true);
        circuloLigado4Enquadramento.setVisible(true);
        circuloDesligado4Enquadramento.setVisible(false);
      } // fim do handle
    }); // fim do setOnMouseClicked

    raiz.getChildren().add(escolha);
    raiz.getChildren().add(enquadramento);

    // Eventos de teclado para enviar a mensagem
    entradaDeTexto.setOnKeyPressed(new EventHandler<KeyEvent>() {
      @Override
      public void handle(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
          if (!entradaDeTexto.getText().trim().isEmpty()) {
            if (!escolha.isVisible()) {
              escolha.setVisible(true);
              barra.setVisible(true);
              entradaDeTexto.setDisable(true);
            } // fim do if
          } // fim do if
        } // fim do if
      } // fim do handle
    }); // fim do setOnKeyPressed

    // Eventos no campo de texto para torna o botao de enviar visivel se e somente se houver texto
    entradaDeTexto.textProperty().addListener((observable, oldValue, newValue) -> {
      enviar.setVisible(!newValue.isEmpty());
    }); // fim do addListener

    // Eventos de clique na imagem de enviar
    enviar.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        entradaDeTexto.fireEvent(
            new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ENTER, false, false, false, false));
      } // fim do handle
    }); // fim do setOnMouseClicked
  } // fim do metodo start

  /* ***************************************************************
  * Metodo: main
  * Funcao: metodo principal
  * Parametros: args (String[])
  * Retorno: void
  *************************************************************** */
  public static void main(String[] args) {
    launch(args);
  } // fim do metodo main
} // fim da classe Principal
