/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 19/06/2024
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
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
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
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class Principal extends Application {
  static Pane raiz; // painel principal
  static TextArea areaDeTextoHost1 = new TextArea(); // area de texto para enviar
  static TextArea areaDeTextoHost2 = new TextArea(); // area de texto para receber
  static TextField entradaDeTexto; // campo de texto para digitar a mensagem
  static ArrayList<HBox> baloesDeTexto = new ArrayList<HBox>(); // baloes de texto
  static Font fonteCustomizada; // fonte customizada
  static int escolhaTemporaria = 0; // escolha temporaria (select)
  static int enquadramentoTemporario = 0; // enquadramento temporario (select)
  static int controleTemporario = 0; // controle temporario (select)
  protected int erroTemporario = 0;
  protected double probabilidadeTemporario = 0;
  protected int fluxoTemporario = 0;
  static ListView<Temporizador> listView;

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

    Pane controle = new Pane();
    controle.setTranslateX(610);
    controle.setTranslateY(205);
    controle.setPrefWidth(460);
    controle.setPrefHeight(313);

    Pane erro = new Pane();
    erro.setTranslateX(610);
    erro.setTranslateY(205);
    erro.setPrefWidth(460);
    erro.setPrefHeight(313);

    Pane fluxo = new Pane();
    fluxo.setTranslateX(610);
    fluxo.setTranslateY(205);
    fluxo.setPrefWidth(460);
    fluxo.setPrefHeight(313);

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

    Image imagemControle = new Image("/img/controleDeErro.png");
    BackgroundImage planoDeFundoImagemControle = new BackgroundImage(imagemControle,
        BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER,
        new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true));

    // Imagem de fundo para a escolha de codificacao
    controle.setBackground(new Background(planoDeFundoImagemControle));
    controle.setVisible(false);
    controle.setStyle("-fx-effect: dropshadow(three-pass-box, black, 40, 0, -5, 5);");

    Image imagemErro = new Image("/img/telinhaErro.png");
    BackgroundImage planoDeFundoImagemErro = new BackgroundImage(imagemErro,
        BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER,
        new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true));

    // Imagem de fundo para a escolha de codificacao
    erro.setBackground(new Background(planoDeFundoImagemErro));
    erro.setVisible(false);
    erro.setStyle("-fx-effect: dropshadow(three-pass-box, black, 40, 0, -5, 5);");

    Image imagemFluxo = new Image("/img/controledeFluxo.png");
    BackgroundImage planoDeFundoImagemFluxo = new BackgroundImage(imagemFluxo,
        BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER,
        new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true));

    // Imagem de fundo para a escolha de fluxo
    fluxo.setBackground(new Background(planoDeFundoImagemFluxo));
    fluxo.setVisible(false);
    fluxo.setStyle("-fx-effect: dropshadow(three-pass-box, black, 40, 0, -5, 5);");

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

    ImageView flecha3 = new ImageView(imagemFlecha);
    flecha3.setFitWidth(40);
    flecha3.setFitHeight(34.8);
    flecha3.setTranslateX(10);
    flecha3.setTranslateY(15);
    flecha3.setCursor(javafx.scene.Cursor.HAND);
    controle.getChildren().add(flecha3);

    ImageView flecha4 = new ImageView(imagemFlecha);
    flecha4.setFitWidth(40);
    flecha4.setFitHeight(34.8);
    flecha4.setTranslateX(10);
    flecha4.setTranslateY(15);
    flecha4.setCursor(javafx.scene.Cursor.HAND);
    erro.getChildren().add(flecha4);

    ImageView flecha5 = new ImageView(imagemFlecha);
    flecha5.setFitWidth(40);
    flecha5.setFitHeight(34.8);
    flecha5.setTranslateX(10);
    flecha5.setTranslateY(15);
    flecha5.setCursor(javafx.scene.Cursor.HAND);
    fluxo.getChildren().add(flecha5);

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

    ImageView enviarImagem3 = new ImageView(imagemEnviar);
    enviarImagem3.setTranslateX(380);
    enviarImagem3.setTranslateY(235);
    enviarImagem3.setFitWidth(60);
    enviarImagem3.setFitHeight(59);
    enviarImagem3.setCursor(javafx.scene.Cursor.HAND);
    controle.getChildren().add(enviarImagem3);

    ImageView enviarImagem4 = new ImageView(imagemEnviar);
    enviarImagem4.setTranslateX(380);
    enviarImagem4.setTranslateY(235);
    enviarImagem4.setFitWidth(60);
    enviarImagem4.setFitHeight(59);
    enviarImagem4.setCursor(javafx.scene.Cursor.HAND);
    erro.getChildren().add(enviarImagem4);

    ImageView enviarImagem5 = new ImageView(imagemEnviar);
    enviarImagem5.setTranslateX(380);
    enviarImagem5.setTranslateY(235);
    enviarImagem5.setFitWidth(60);
    enviarImagem5.setFitHeight(59);
    enviarImagem5.setCursor(javafx.scene.Cursor.HAND);
    fluxo.getChildren().add(enviarImagem5);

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

    ImageView circuloDesligado1Controle = new ImageView(imagemCirculoDesligado1);
    circuloDesligado1Controle.setTranslateX(30);
    circuloDesligado1Controle.setTranslateY(95);
    circuloDesligado1Controle.setFitWidth(30);
    circuloDesligado1Controle.setFitHeight(30);
    circuloDesligado1Controle.setCursor(javafx.scene.Cursor.HAND);
    controle.getChildren().add(circuloDesligado1Controle);
    circuloDesligado1Controle.setVisible(false);

    ImageView circuloDesligado1Fluxo = new ImageView(imagemCirculoDesligado1);
    circuloDesligado1Fluxo.setTranslateX(30);
    circuloDesligado1Fluxo.setTranslateY(97);
    circuloDesligado1Fluxo.setFitWidth(30);
    circuloDesligado1Fluxo.setFitHeight(30);
    circuloDesligado1Fluxo.setCursor(javafx.scene.Cursor.HAND);
    fluxo.getChildren().add(circuloDesligado1Fluxo);
    circuloDesligado1Fluxo.setVisible(false);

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

    ImageView circuloDesligado2Controle = new ImageView(imagemCirculoDesligado2);
    circuloDesligado2Controle.setTranslateX(30);
    circuloDesligado2Controle.setTranslateY(133);
    circuloDesligado2Controle.setFitWidth(30);
    circuloDesligado2Controle.setFitHeight(30);
    circuloDesligado2Controle.setCursor(javafx.scene.Cursor.HAND);
    controle.getChildren().add(circuloDesligado2Controle);

    ImageView circuloDesligado2Fluxo = new ImageView(imagemCirculoDesligado2);
    circuloDesligado2Fluxo.setTranslateX(30);
    circuloDesligado2Fluxo.setTranslateY(157);
    circuloDesligado2Fluxo.setFitWidth(30);
    circuloDesligado2Fluxo.setFitHeight(30);
    circuloDesligado2Fluxo.setCursor(javafx.scene.Cursor.HAND);
    fluxo.getChildren().add(circuloDesligado2Fluxo);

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

    ImageView circuloDesligado3Controle = new ImageView(imagemCirculoDesligado3);
    circuloDesligado3Controle.setTranslateX(30);
    circuloDesligado3Controle.setTranslateY(176);
    circuloDesligado3Controle.setFitWidth(30);
    circuloDesligado3Controle.setFitHeight(30);
    circuloDesligado3Controle.setCursor(javafx.scene.Cursor.HAND);
    controle.getChildren().add(circuloDesligado3Controle);

    ImageView circuloDesligado3Fluxo = new ImageView(imagemCirculoDesligado3);
    circuloDesligado3Fluxo.setTranslateX(30);
    circuloDesligado3Fluxo.setTranslateY(219);
    circuloDesligado3Fluxo.setFitWidth(30);
    circuloDesligado3Fluxo.setFitHeight(30);
    circuloDesligado3Fluxo.setCursor(javafx.scene.Cursor.HAND);
    fluxo.getChildren().add(circuloDesligado3Fluxo);

    ImageView circuloDesligado4Enquadramento = new ImageView(imagemCirculoDesligado3);
    circuloDesligado4Enquadramento.setTranslateX(30);
    circuloDesligado4Enquadramento.setTranslateY(220);
    circuloDesligado4Enquadramento.setFitWidth(30);
    circuloDesligado4Enquadramento.setFitHeight(30);
    circuloDesligado4Enquadramento.setCursor(javafx.scene.Cursor.HAND);
    enquadramento.getChildren().add(circuloDesligado4Enquadramento);

    ImageView circuloDesligado4Controle = new ImageView(imagemCirculoDesligado3);
    circuloDesligado4Controle.setTranslateX(30);
    circuloDesligado4Controle.setTranslateY(220);
    circuloDesligado4Controle.setFitWidth(30);
    circuloDesligado4Controle.setFitHeight(30);
    circuloDesligado4Controle.setCursor(javafx.scene.Cursor.HAND);
    controle.getChildren().add(circuloDesligado4Controle);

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

    ImageView circuloLigado1Controle = new ImageView(ImagemCirculoLigado1);
    circuloLigado1Controle.setTranslateX(30);
    circuloLigado1Controle.setTranslateY(95);
    circuloLigado1Controle.setFitWidth(30);
    circuloLigado1Controle.setFitHeight(30);
    circuloLigado1Controle.setCursor(javafx.scene.Cursor.HAND);
    controle.getChildren().add(circuloLigado1Controle);

    ImageView circuloLigado1Fluxo = new ImageView(ImagemCirculoLigado1);
    circuloLigado1Fluxo.setTranslateX(30);
    circuloLigado1Fluxo.setTranslateY(97);
    circuloLigado1Fluxo.setFitWidth(30);
    circuloLigado1Fluxo.setFitHeight(30);
    circuloLigado1Fluxo.setCursor(javafx.scene.Cursor.HAND);
    fluxo.getChildren().add(circuloLigado1Fluxo);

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

    ImageView circuloLigado2Controle = new ImageView(imagemCirculoLigado2);
    circuloLigado2Controle.setTranslateX(30);
    circuloLigado2Controle.setTranslateY(133);
    circuloLigado2Controle.setFitWidth(30);
    circuloLigado2Controle.setFitHeight(30);
    circuloLigado2Controle.setCursor(javafx.scene.Cursor.HAND);
    controle.getChildren().add(circuloLigado2Controle);
    circuloLigado2Controle.setVisible(false);

    ImageView circuloLigado2Fluxo = new ImageView(imagemCirculoLigado2);
    circuloLigado2Fluxo.setTranslateX(30);
    circuloLigado2Fluxo.setTranslateY(157);
    circuloLigado2Fluxo.setFitWidth(30);
    circuloLigado2Fluxo.setFitHeight(30);
    circuloLigado2Fluxo.setCursor(javafx.scene.Cursor.HAND);
    fluxo.getChildren().add(circuloLigado2Fluxo);
    circuloLigado2Fluxo.setVisible(false);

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

    ImageView circuloLigado3Controle = new ImageView(ImagemCirculoLigado3);
    circuloLigado3Controle.setTranslateX(30);
    circuloLigado3Controle.setTranslateY(176);
    circuloLigado3Controle.setFitWidth(30);
    circuloLigado3Controle.setFitHeight(30);
    circuloLigado3Controle.setCursor(javafx.scene.Cursor.HAND);
    controle.getChildren().add(circuloLigado3Controle);
    circuloLigado3Controle.setVisible(false);

    ImageView circuloLigado3Fluxo = new ImageView(ImagemCirculoLigado3);
    circuloLigado3Fluxo.setTranslateX(30);
    circuloLigado3Fluxo.setTranslateY(219);
    circuloLigado3Fluxo.setFitWidth(30);
    circuloLigado3Fluxo.setFitHeight(30);
    circuloLigado3Fluxo.setCursor(javafx.scene.Cursor.HAND);
    fluxo.getChildren().add(circuloLigado3Fluxo);
    circuloLigado3Fluxo.setVisible(false);

    ImageView circuloLigado4Enquadramento = new ImageView(ImagemCirculoLigado3);
    circuloLigado4Enquadramento.setTranslateX(30);
    circuloLigado4Enquadramento.setTranslateY(220);
    circuloLigado4Enquadramento.setFitWidth(30);
    circuloLigado4Enquadramento.setFitHeight(30);
    circuloLigado4Enquadramento.setCursor(javafx.scene.Cursor.HAND);
    enquadramento.getChildren().add(circuloLigado4Enquadramento);
    circuloLigado4Enquadramento.setVisible(false);

    ImageView circuloLigado4Controle = new ImageView(ImagemCirculoLigado3);
    circuloLigado4Controle.setTranslateX(30);
    circuloLigado4Controle.setTranslateY(220);
    circuloLigado4Controle.setFitWidth(30);
    circuloLigado4Controle.setFitHeight(30);
    circuloLigado4Controle.setCursor(javafx.scene.Cursor.HAND);
    controle.getChildren().add(circuloLigado4Controle);
    circuloLigado4Controle.setVisible(false);

    Image branco = new Image("/img/Layer 2.png");
    ImageView brancoImagem = new ImageView(branco);
    brancoImagem.setTranslateX(20);
    brancoImagem.setTranslateY(220);
    brancoImagem.setPreserveRatio(true);
    brancoImagem.setFitWidth(350);
    brancoImagem.setVisible(true);
    enquadramento.getChildren().add(brancoImagem);

    StackPane dropdownPane = new StackPane();
    dropdownPane.setCursor(javafx.scene.Cursor.HAND);
    dropdownPane.setStyle(("fx-background-color: black;"));
    dropdownPane.setTranslateY(110);
    erro.getChildren().add(dropdownPane);
  
    StackPane dropdownPane2 = new StackPane();
    dropdownPane2.setStyle(("fx-background-color: black;"));
    dropdownPane2.setCursor(javafx.scene.Cursor.HAND);
    dropdownPane2.setTranslateX(235);
    dropdownPane2.setTranslateY(110);
    erro.getChildren().add(dropdownPane2);

    Image dropdown = new Image("/img/Layer 1.png");
    ImageView dropdown1 = new ImageView(dropdown);
    dropdown1.setTranslateX(5);
    //dropdown1.setTranslateY(110);
    dropdown1.setFitWidth(225);
    dropdown1.setFitHeight(50);
    dropdownPane.getChildren().add(dropdown1);

    Image dropCut = new Image("/img/drop.png");
    ImageView drop1 = new ImageView(dropCut);
    drop1.setTranslateX(92);
    drop1.setTranslateY(1);
    drop1.setPreserveRatio(true);
    drop1.setFitHeight(40);
    drop1.setVisible(false);
    dropdownPane.getChildren().add(drop1);

    ImageView dropdown2 = new ImageView(dropdown);
    //dropdown2.setTranslateY(110);
    dropdown2.setFitWidth(225);
    dropdown2.setFitHeight(50);
    dropdownPane2.getChildren().add(dropdown2);

    ImageView drop2 = new ImageView(dropCut);
    drop2.setTranslateX(87);
    drop2.setTranslateY(1);
    drop2.setPreserveRatio(true);
    drop2.setFitHeight(40);
    drop2.setVisible(false);
    dropdownPane2.getChildren().add(drop2);

    VBox content = new VBox();

    Image bar1 = new Image("/img/bar (1).png");
    ImageView barra1 = new ImageView(bar1);
    barra1.setPreserveRatio(true);
    barra1.setFitWidth(225);
    barra1.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra1);

    Image bar15 = new Image("/img/bar (15).png");
    ImageView barra15 = new ImageView(bar15);
    barra15.setPreserveRatio(true);
    barra15.setFitWidth(225);
    barra15.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra15);

    Image bar14 = new Image("/img/bar (14).png");
    ImageView barra14 = new ImageView(bar14);
    barra14.setPreserveRatio(true);
    barra14.setFitWidth(225);
    barra14.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra14);

    Image bar13 = new Image("/img/bar (13).png");
    ImageView barra13 = new ImageView(bar13);
    barra13.setPreserveRatio(true);
    barra13.setFitWidth(225);
    barra13.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra13);

    Image bar12 = new Image("/img/bar (12).png");
    ImageView barra12 = new ImageView(bar12);
    barra12.setPreserveRatio(true);
    barra12.setFitWidth(225);
    barra12.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra12);

    Image bar16 = new Image("/img/bar (16).png");
    ImageView barra16 = new ImageView(bar16);
    barra16.setPreserveRatio(true);
    barra16.setFitWidth(225);
    barra16.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra16);

    Image bar2 = new Image("/img/bar (2).png");
    ImageView barra2 = new ImageView(bar2);
    barra2.setPreserveRatio(true);
    barra2.setFitWidth(225);
    barra2.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra2);

    Image bar3 = new Image("/img/bar (3).png");
    ImageView barra3 = new ImageView(bar3);
    barra3.setPreserveRatio(true);
    barra3.setFitWidth(225);
    barra3.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra3);

    Image bar4 = new Image("/img/bar (4).png");
    ImageView barra4 = new ImageView(bar4);
    barra4.setPreserveRatio(true);
    barra4.setFitWidth(225);
    barra4.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra4);

    Image bar5 = new Image("/img/bar (5).png");
    ImageView barra5 = new ImageView(bar5);
    barra5.setPreserveRatio(true);
    barra5.setFitWidth(225);
    barra5.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra5);

    Image bar6 = new Image("/img/bar (6).png");
    ImageView barra6 = new ImageView(bar6);
    barra6.setPreserveRatio(true);
    barra6.setFitWidth(225);
    barra6.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra6);

    Image bar7 = new Image("/img/bar (7).png");
    ImageView barra7 = new ImageView(bar7);
    barra7.setPreserveRatio(true);
    barra7.setFitWidth(225);
    barra7.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra7);

    Image bar8 = new Image("/img/bar (8).png");
    ImageView barra8 = new ImageView(bar8);
    barra8.setPreserveRatio(true);
    barra8.setFitWidth(225);
    barra8.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra8);

    Image bar9 = new Image("/img/bar (9).png");
    ImageView barra9 = new ImageView(bar9);
    barra9.setPreserveRatio(true);
    barra9.setFitWidth(225);
    barra9.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra9);

    Image bar10 = new Image("/img/bar (10).png");
    ImageView barra10 = new ImageView(bar10);
    barra10.setPreserveRatio(true);
    barra10.setFitWidth(225);
    barra10.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra10);

    Image bar11 = new Image("/img/bar (11).png");
    ImageView barra11 = new ImageView(bar11);
    barra11.setPreserveRatio(true);
    barra11.setFitWidth(225);
    barra11.setCursor(javafx.scene.Cursor.HAND);
    content.getChildren().add(barra11);

    ScrollPane scroll = new ScrollPane();
    scroll.setTranslateX(5);
    scroll.setTranslateY(160);
    scroll.setPrefWidth(230);
    scroll.setPrefHeight(150);
    scroll.setStyle("-fx-background-color: transparent;" + "-fx-background: transparent;" + "-fx-border-color: transparent;");
    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scroll.setFitToWidth(true);
    scroll.setFitToHeight(true);
    scroll.setContent(content);
    scroll.setVisible(false);
    erro.getChildren().add(scroll);

    dropdownPane.setOnMouseClicked(e -> {
      if (scroll.isVisible()) {
        scroll.setVisible(false);
        drop1.setVisible(false);
      } else {
        scroll.setVisible(true);
        drop1.setVisible(true);
      } // fim do if
    });

    VBox content2 = new VBox();

    Image bit1 = new Image("/img/bits (2).png");
    ImageView bit1View = new ImageView(bit1);
    bit1View.setPreserveRatio(true);
    bit1View.setFitWidth(225);
    bit1View.setCursor(javafx.scene.Cursor.HAND);
    content2.getChildren().add(bit1View);

    Image bit2 = new Image("/img/bits (3).png");
    ImageView bit2View = new ImageView(bit2);
    bit2View.setPreserveRatio(true);
    bit2View.setFitWidth(225);
    bit2View.setCursor(javafx.scene.Cursor.HAND);
    content2.getChildren().add(bit2View);

    Image bit3 = new Image("/img/bits (1).png");
    ImageView bit3View = new ImageView(bit3);
    bit3View.setPreserveRatio(true);
    bit3View.setFitWidth(225);
    bit3View.setCursor(javafx.scene.Cursor.HAND);
    content2.getChildren().add(bit3View);

    ScrollPane scroll2 = new ScrollPane();
    scroll2.setTranslateX(235);
    scroll2.setTranslateY(160);
    scroll2.setPrefWidth(230);
    scroll2.setPrefHeight(150);
    scroll2.setStyle("-fx-background-color: transparent;" + "-fx-background: white;" + "-fx-border-color: transparent;");
    scroll2.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scroll2.setFitToWidth(true);
    scroll2.setFitToHeight(true);
    scroll2.setContent(content2);
    scroll2.setVisible(false);
    erro.getChildren().add(scroll2);

    dropdownPane2.setOnMouseClicked(e -> {
      if (scroll2.isVisible()) {
        scroll2.setVisible(false);
        drop2.setVisible(false);
      } else {
        scroll2.setVisible(true);
        drop2.setVisible(true);
      } // fim do if
    });

    Image p0 = new Image("/img/0%.png");
    ImageView p0View = new ImageView(p0);
    p0View.setTranslateX(-65);
    p0View.setPreserveRatio(true);
    p0View.setFitHeight(22);
    dropdownPane.getChildren().add(p0View);

    Image p001 = new Image("/img/0.01%.png");
    ImageView p001View = new ImageView(p001);
    p001View.setTranslateX(-60);
    p001View.setPreserveRatio(true);
    p001View.setFitHeight(22);
    p001View.setVisible(false);
    dropdownPane.getChildren().add(p001View);

    Image p005 = new Image("/img/0.05%.png");
    ImageView p005View = new ImageView(p005);
    p005View.setTranslateX(-60);
    p005View.setPreserveRatio(true);
    p005View.setFitHeight(22);
    p005View.setVisible(false);
    dropdownPane.getChildren().add(p005View);

    Image p01 = new Image("/img/0.1%.png");
    ImageView p01View = new ImageView(p01);
    p01View.setTranslateX(-65);
    p01View.setPreserveRatio(true);
    p01View.setFitHeight(22);
    p01View.setVisible(false);
    dropdownPane.getChildren().add(p01View);

    Image p05 = new Image("/img/0.5%.png");
    ImageView p05View = new ImageView(p05);
    p05View.setTranslateX(-65);
    p05View.setPreserveRatio(true);
    p05View.setFitHeight(22);
    p05View.setVisible(false);
    dropdownPane.getChildren().add(p05View);

    Image p1 = new Image("/img/1%.png");
    ImageView p1View = new ImageView(p1);
    p1View.setTranslateX(-70);
    p1View.setPreserveRatio(true);
    p1View.setFitHeight(22);
    p1View.setVisible(false);
    dropdownPane.getChildren().add(p1View);

    Image p10 = new Image("/img/10%.png");
    ImageView p10View = new ImageView(p10);
    p10View.setTranslateX(-70);
    p10View.setPreserveRatio(true);
    p10View.setFitHeight(22);
    p10View.setVisible(false);
    dropdownPane.getChildren().add(p10View);

    Image p20 = new Image("/img/20%.png");
    ImageView p20View = new ImageView(p20);
    p20View.setTranslateX(-70);
    p20View.setPreserveRatio(true);
    p20View.setFitHeight(22);
    p20View.setVisible(false);
    dropdownPane.getChildren().add(p20View);

    Image p30 = new Image("/img/30%.png");
    ImageView p30View = new ImageView(p30);
    p30View.setTranslateX(-70);
    p30View.setPreserveRatio(true);
    p30View.setFitHeight(22);
    p30View.setVisible(false);
    dropdownPane.getChildren().add(p30View);

    Image p40 = new Image("/img/40%.png");
    ImageView p40View = new ImageView(p40);
    p40View.setTranslateX(-70);
    p40View.setPreserveRatio(true);
    p40View.setFitHeight(22);
    p40View.setVisible(false);
    dropdownPane.getChildren().add(p40View);

    Image p50 = new Image("/img/50%.png");
    ImageView p50View = new ImageView(p50);
    p50View.setTranslateX(-70);
    p50View.setPreserveRatio(true);
    p50View.setFitHeight(22);
    p50View.setVisible(false);
    dropdownPane.getChildren().add(p50View);

    Image p60 = new Image("/img/60%.png");
    ImageView p60View = new ImageView(p60);
    p60View.setTranslateX(-70);
    p60View.setPreserveRatio(true);
    p60View.setFitHeight(22);
    p60View.setVisible(false);
    dropdownPane.getChildren().add(p60View);

    Image p70 = new Image("/img/70%.png");
    ImageView p70View = new ImageView(p70);
    p70View.setTranslateX(-70);
    p70View.setPreserveRatio(true);
    p70View.setFitHeight(22);
    p70View.setVisible(false);
    dropdownPane.getChildren().add(p70View);

    Image p80 = new Image("/img/80%.png");
    ImageView p80View = new ImageView(p80);
    p80View.setTranslateX(-70);
    p80View.setPreserveRatio(true);
    p80View.setFitHeight(22);
    p80View.setVisible(false);
    dropdownPane.getChildren().add(p80View);

    Image p90 = new Image("/img/90%.png");
    ImageView p90View = new ImageView(p90);
    p90View.setTranslateX(-70);
    p90View.setPreserveRatio(true);
    p90View.setFitHeight(22);
    p90View.setVisible(false);
    dropdownPane.getChildren().add(p90View);

    Image p100 = new Image("/img/100%.png");
    ImageView p100View = new ImageView(p100);
    p100View.setTranslateX(-65);
    p100View.setPreserveRatio(true);
    p100View.setFitHeight(22);
    p100View.setVisible(false);
    dropdownPane.getChildren().add(p100View);

    Image bits1 = new Image("/img/1 bit.png");
    ImageView bits1View = new ImageView(bits1);
    bits1View.setTranslateX(-65);
    bits1View.setPreserveRatio(true);
    bits1View.setFitHeight(22);
    dropdownPane2.getChildren().add(bits1View);

    Image bits2 = new Image("/img/2 bits.png");
    ImageView bits2View = new ImageView(bits2);
    bits2View.setTranslateX(-60);
    bits2View.setPreserveRatio(true);
    bits2View.setFitHeight(22);
    bits2View.setVisible(false);
    dropdownPane2.getChildren().add(bits2View);

    Image bits3 = new Image("/img/3 bits.png");
    ImageView bits3View = new ImageView(bits3);
    bits3View.setTranslateX(-60);
    bits3View.setPreserveRatio(true);
    bits3View.setFitHeight(22);
    bits3View.setVisible(false);
    dropdownPane2.getChildren().add(bits3View);

    barra1.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(true);
        p10View.setVisible(false);
        p20View.setVisible(false);
        p30View.setVisible(false);
        p40View.setVisible(false);
        p50View.setVisible(false);
        p60View.setVisible(false);
        p70View.setVisible(false);
        p80View.setVisible(false);
        p90View.setVisible(false);
        p100View.setVisible(false);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(false);
        p005View.setVisible(false);
        p01View.setVisible(false);
        p05View.setVisible(false);
        p1View.setVisible(false);
        probabilidadeTemporario = 0;
      } // fim do handle
    }); // fim do setOnMouseClicked

    barra15.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(false);
        p10View.setVisible(false);
        p20View.setVisible(false);
        p30View.setVisible(false);
        p40View.setVisible(false);
        p50View.setVisible(false);
        p60View.setVisible(false);
        p70View.setVisible(false);
        p80View.setVisible(false);
        p90View.setVisible(false);
        p100View.setVisible(false);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(true);
        p005View.setVisible(false);
        p01View.setVisible(false);
        p05View.setVisible(false);
        p1View.setVisible(false);
        probabilidadeTemporario = 0.0001;
      } // fim do handle
    }); // fim do setOnMouseClicked

    barra14.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(false);
        p10View.setVisible(false);
        p20View.setVisible(false);
        p30View.setVisible(false);
        p40View.setVisible(false);
        p50View.setVisible(false);
        p60View.setVisible(false);
        p70View.setVisible(false);
        p80View.setVisible(false);
        p90View.setVisible(false);
        p100View.setVisible(false);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(false);
        p005View.setVisible(true);
        p01View.setVisible(false);
        p05View.setVisible(false);
        p1View.setVisible(false);
        probabilidadeTemporario = 0.0005;
      } // fim do handle
    }); // fim do setOnMouseClicked

    barra13.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(false);
        p10View.setVisible(false);
        p20View.setVisible(false);
        p30View.setVisible(false);
        p40View.setVisible(false);
        p50View.setVisible(false);
        p60View.setVisible(false);
        p70View.setVisible(false);
        p80View.setVisible(false);
        p90View.setVisible(false);
        p100View.setVisible(false);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(false);
        p005View.setVisible(false);
        p01View.setVisible(true);
        p05View.setVisible(false);
        p1View.setVisible(false);
        probabilidadeTemporario = 0.001;
      } // fim do handle
    }); // fim do setOnMouseClicked

    barra12.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(false);
        p10View.setVisible(false);
        p20View.setVisible(false);
        p30View.setVisible(false);
        p40View.setVisible(false);
        p50View.setVisible(false);
        p60View.setVisible(false);
        p70View.setVisible(false);
        p80View.setVisible(false);
        p90View.setVisible(false);
        p100View.setVisible(false);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(false);
        p005View.setVisible(false);
        p01View.setVisible(false);
        p05View.setVisible(true);
        p1View.setVisible(false);
        probabilidadeTemporario = 0.005;
      } // fim do handle
    }); // fim do setOnMouseClicked

    barra16.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(false);
        p10View.setVisible(false);
        p20View.setVisible(false);
        p30View.setVisible(false);
        p40View.setVisible(false);
        p50View.setVisible(false);
        p60View.setVisible(false);
        p70View.setVisible(false);
        p80View.setVisible(false);
        p90View.setVisible(false);
        p100View.setVisible(false);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(false);
        p005View.setVisible(false);
        p01View.setVisible(false);
        p05View.setVisible(false);
        p1View.setVisible(true);
        probabilidadeTemporario = 0.01;
      } // fim do handle
    }); // fim do setOnMouseClicked

    barra2.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(false);
        p10View.setVisible(true);
        p20View.setVisible(false);
        p30View.setVisible(false);
        p40View.setVisible(false);
        p50View.setVisible(false);
        p60View.setVisible(false);
        p70View.setVisible(false);
        p80View.setVisible(false);
        p90View.setVisible(false);
        p100View.setVisible(false);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(false);
        p005View.setVisible(false);
        p01View.setVisible(false);
        p05View.setVisible(false);
        p1View.setVisible(false);
        probabilidadeTemporario = 0.1;
      } // fim do handle
    }); // fim do setOnMouseClicked

    barra3.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(false);
        p10View.setVisible(false);
        p20View.setVisible(true);
        p30View.setVisible(false);
        p40View.setVisible(false);
        p50View.setVisible(false);
        p60View.setVisible(false);
        p70View.setVisible(false);
        p80View.setVisible(false);
        p90View.setVisible(false);
        p100View.setVisible(false);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(false);
        p005View.setVisible(false);
        p01View.setVisible(false);
        p05View.setVisible(false);
        p1View.setVisible(false);
        probabilidadeTemporario = 0.2;
      } // fim do handle
    }); // fim do setOnMouseClicked

    barra4.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(false);
        p10View.setVisible(false);
        p20View.setVisible(false);
        p30View.setVisible(true);
        p40View.setVisible(false);
        p50View.setVisible(false);
        p60View.setVisible(false);
        p70View.setVisible(false);
        p80View.setVisible(false);
        p90View.setVisible(false);
        p100View.setVisible(false);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(false);
        p005View.setVisible(false);
        p01View.setVisible(false);
        p05View.setVisible(false);
        p1View.setVisible(false);
        probabilidadeTemporario = 0.3;
      } // fim do handle
    }); // fim do setOnMouseClicked

    barra5.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(false);
        p10View.setVisible(false);
        p20View.setVisible(false);
        p30View.setVisible(false);
        p40View.setVisible(true);
        p50View.setVisible(false);
        p60View.setVisible(false);
        p70View.setVisible(false);
        p80View.setVisible(false);
        p90View.setVisible(false);
        p100View.setVisible(false);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(false);
        p005View.setVisible(false);
        p01View.setVisible(false);
        p05View.setVisible(false);
        p1View.setVisible(false);
        probabilidadeTemporario = 0.4;
      } // fim do handle
    }); // fim do setOnMouseClicked

    barra6.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(false);
        p10View.setVisible(false);
        p20View.setVisible(false);
        p30View.setVisible(false);
        p40View.setVisible(false);
        p50View.setVisible(true);
        p60View.setVisible(false);
        p70View.setVisible(false);
        p80View.setVisible(false);
        p90View.setVisible(false);
        p100View.setVisible(false);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(false);
        p005View.setVisible(false);
        p01View.setVisible(false);
        p05View.setVisible(false);
        p1View.setVisible(false);
        probabilidadeTemporario = 0.5;
      } // fim do handle
    }); // fim do setOnMouseClicked

    barra7.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(false);
        p10View.setVisible(false);
        p20View.setVisible(false);
        p30View.setVisible(false);
        p40View.setVisible(false);
        p50View.setVisible(false);
        p60View.setVisible(true);
        p70View.setVisible(false);
        p80View.setVisible(false);
        p90View.setVisible(false);
        p100View.setVisible(false);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(false);
        p005View.setVisible(false);
        p01View.setVisible(false);
        p05View.setVisible(false);
        p1View.setVisible(false);
        probabilidadeTemporario = 0.6;
      } // fim do handle
    }); // fim do setOnMouseClicked

    barra8.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(false);
        p10View.setVisible(false);
        p20View.setVisible(false);
        p30View.setVisible(false);
        p40View.setVisible(false);
        p50View.setVisible(false);
        p60View.setVisible(false);
        p70View.setVisible(true);
        p80View.setVisible(false);
        p90View.setVisible(false);
        p100View.setVisible(false);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(false);
        p005View.setVisible(false);
        p01View.setVisible(false);
        p05View.setVisible(false);
        p1View.setVisible(false);
        probabilidadeTemporario = 0.7;
      } // fim do handle
    }); // fim do setOnMouseClicked

    barra9.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(false);
        p10View.setVisible(false);
        p20View.setVisible(false);
        p30View.setVisible(false);
        p40View.setVisible(false);
        p50View.setVisible(false);
        p60View.setVisible(false);
        p70View.setVisible(false);
        p80View.setVisible(true);
        p90View.setVisible(false);
        p100View.setVisible(false);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(false);
        p005View.setVisible(false);
        p01View.setVisible(false);
        p05View.setVisible(false);
        p1View.setVisible(false);
        probabilidadeTemporario = 0.8;
      } // fim do handle
    }); // fim do setOnMouseClicked

    barra10.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(false);
        p10View.setVisible(false);
        p20View.setVisible(false);
        p30View.setVisible(false);
        p40View.setVisible(false);
        p50View.setVisible(false);
        p60View.setVisible(false);
        p70View.setVisible(false);
        p80View.setVisible(false);
        p90View.setVisible(true);
        p100View.setVisible(false);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(false);
        p005View.setVisible(false);
        p01View.setVisible(false);
        p05View.setVisible(false);
        p1View.setVisible(false);
        probabilidadeTemporario = 0.9;
      } // fim do handle
    }); // fim do setOnMouseClicked

    barra11.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        p0View.setVisible(false);
        p10View.setVisible(false);
        p20View.setVisible(false);
        p30View.setVisible(false);
        p40View.setVisible(false);
        p50View.setVisible(false);
        p60View.setVisible(false);
        p70View.setVisible(false);
        p80View.setVisible(false);
        p90View.setVisible(false);
        p100View.setVisible(true);
        scroll.setVisible(false);
        drop1.setVisible(false);
        p001View.setVisible(false);
        p005View.setVisible(false);
        p01View.setVisible(false);
        p05View.setVisible(false);
        p1View.setVisible(false);
        probabilidadeTemporario = 1;
      } // fim do handle
    }); // fim do setOnMouseClicked

    bit1View.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        bits1View.setVisible(true);
        bits2View.setVisible(false);
        bits3View.setVisible(false);
        scroll2.setVisible(false);
        drop2.setVisible(false);
        erroTemporario = 0;
      } // fim do handle
    }); // fim do setOnMouseClicked

    bit2View.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        bits1View.setVisible(false);
        bits2View.setVisible(true);
        bits3View.setVisible(false);
        scroll2.setVisible(false);
        drop2.setVisible(false);
        erroTemporario = 1;
      } // fim do handle
    }); // fim do setOnMouseClicked

    bit3View.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        bits1View.setVisible(false);
        bits2View.setVisible(false);
        bits3View.setVisible(true);
        scroll2.setVisible(false);
        drop2.setVisible(false);
        erroTemporario = 2;
      } // fim do handle
    }); // fim do setOnMouseClicked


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

    flecha3.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        controle.setVisible(false);
        circuloDesligado1Controle.fireEvent(new MouseEvent(MouseEvent.MOUSE_CLICKED, 0, 0, 0, 0, null, 0,
            false, false, false, false, false, false, false, false, false, false, null));
        enquadramento.setVisible(true);
      } // fim do handle
    }); // fim do setOnMouseClicked

    flecha4.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        erro.setVisible(false);
        barra1.fireEvent(new MouseEvent(MouseEvent.MOUSE_CLICKED, 0, 0, 0, 0, null, 0,
            false, false, false, false, false, false, false, false, false, false, null));
        bit1View.fireEvent(new MouseEvent(MouseEvent.MOUSE_CLICKED, 0, 0, 0, 0, null, 0,
            false, false, false, false, false, false, false, false, false, false, null));
        controle.setVisible(true);
      } // fim do handle
    }); // fim do setOnMouseClicked

    flecha5.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        fluxo.setVisible(false);
        circuloDesligado1Fluxo.fireEvent(new MouseEvent(MouseEvent.MOUSE_CLICKED, 0, 0, 0, 0, null, 0,
            false, false, false, false, false, false, false, false, false, false, null));
        erro.setVisible(true);
      } // fim do handle
    }); // fim do setOnMouseClicked

    // Eventos de clique no botao de enviar
    enviarImagem.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        escolha.setVisible(false);
        CamadaFisicaHost1.tipoDeCodificacao = escolhaTemporaria;
        CamadaFisicaHost2.tipoDeDecodificacao = escolhaTemporaria;
        enquadramento.setVisible(true);
      } // fim do handle
    }); // fim do setOnMouseClicked

    // Eventos de clique no botao de enviar
    enviarImagem2.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        enquadramento.setVisible(false);
        CamadaEnlaceDadosHost1.tipoDeEnquadramento = enquadramentoTemporario;
        CamadaEnlaceDadosHost2.tipoDeEnquadramento = enquadramentoTemporario;
        controle.setVisible(true);
      } // fim do handle
    }); // fim do setOnMouseClicked

    // Eventos de clique no botao de enviar
    enviarImagem3.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        controle.setVisible(false);
        CamadaEnlaceDadosHost1.tipoDeControleDeErro = controleTemporario;
        CamadaEnlaceDadosHost2.tipoDeControleDeErro = controleTemporario;
        erro.setVisible(true);
      } // fim do handle
    }); // fim do setOnMouseClicked

    enviarImagem4.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        erro.setVisible(false);
        MeioDeComunicacao.tipoDeDeteccaoDeErro = erroTemporario;
        MeioDeComunicacao.probabilidade = probabilidadeTemporario;
        fluxo.setVisible(true);
      } // fim do handle
    }); // fim do setOnMouseClicked

    // Eventos de clique no botao de enviar
    enviarImagem5.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        fluxo.setVisible(false);
        CamadaEnlaceDadosHost1.tipoDeJanelaDeslizante = fluxoTemporario;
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

        StringBuilder arteAsciiHost1 = new StringBuilder();
        arteAsciiHost1.append("                 __  __           __     ___\n");
        arteAsciiHost1.append("                / / / /___  _____/ /_   <  /\n");
        arteAsciiHost1.append("               / /_/ / __ \\/ ___/ __/   / / \n"); 
        arteAsciiHost1.append("              / __  / /_/ (__  ) /_    / /  \n");
        arteAsciiHost1.append("             /_/ /_/\\____/____/\\__/   /_/   \n"); 

        areaDeTextoHost1.setText(arteAsciiHost1.toString());

        StringBuilder arteAsciiHost2 = new StringBuilder();
        arteAsciiHost2.append("               __  __           __     ___ \n");
        arteAsciiHost2.append("              / / / /___  _____/ /_   |__ \\\n");
        arteAsciiHost2.append("             / /_/ / __ \\/ ___/ __/   __/ /\n");
        arteAsciiHost2.append("            / __  / /_/ (__  ) /_    / __/ \n");
        arteAsciiHost2.append("           /_/ /_/\\____/____/\\__/   /____/ \n");

        areaDeTextoHost2.setText(arteAsciiHost2.toString());

        // Fonte Monospaced para a arte ascii sair sem problemas
        Font fonte = Font.font("Monospaced", 14);

        areaDeTextoHost1.setFont(fonte);
        areaDeTextoHost2.setFont(fonte);

        areaDeTextoHost1.setStyle(
            "-fx-background-color: transparent; -fx-control-inner-background:#000000; -fx-text-fill: lightgreen;");

        areaDeTextoHost1.setTranslateX(-5);
        areaDeTextoHost1.setWrapText(true);
        areaDeTextoHost1.setPrefWidth(505);
        areaDeTextoHost1.setPrefHeight(280);
        areaDeTextoHost1.setEditable(false);

        areaDeTextoHost2.setStyle(
            "-fx-background-color: transparent; -fx-control-inner-background:#000000; -fx-text-fill: lightgreen;");

        areaDeTextoHost2.setTranslateX(-5);
        areaDeTextoHost2.setTranslateY(275);
        areaDeTextoHost2.setWrapText(true);
        areaDeTextoHost2.setPrefWidth(505);
        areaDeTextoHost2.setPrefHeight(290);
        areaDeTextoHost2.setEditable(false);

        // Instanciando a classe de animacao
        new AnimacaoFluxoDeBits();

        if (!raiz.getChildren().contains(areaDeTextoHost2)) {
          raiz.getChildren().add(areaDeTextoHost2);
        } // fim do if

        if (!raiz.getChildren().contains(areaDeTextoHost1)) {
          raiz.getChildren().add(areaDeTextoHost1);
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

        listView.getItems().clear();
        // Instanciando a classe de aplicacao transmissora passando o texto digitado
        AplicacaoHost1 appTransmissora = new AplicacaoHost1();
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
        brancoImagem.setVisible(true);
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

    circuloDesligado1Controle.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        controleTemporario = 0;
        circuloLigado1Controle.setVisible(true);
        circuloDesligado1Controle.setVisible(false);
        circuloLigado2Controle.setVisible(false);
        circuloDesligado2Controle.setVisible(true);
        circuloLigado3Controle.setVisible(false);
        circuloDesligado3Controle.setVisible(true);
        circuloDesligado4Controle.setVisible(true);
        circuloLigado4Controle.setVisible(false);
      } // fim do handle
    }); // fim do setOnMouseClicked

    circuloDesligado1Fluxo.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        fluxoTemporario = 0;
        circuloLigado1Fluxo.setVisible(true);
        circuloDesligado1Fluxo.setVisible(false);
        circuloLigado2Fluxo.setVisible(false);
        circuloDesligado2Fluxo.setVisible(true);
        circuloLigado3Fluxo.setVisible(false);
        circuloDesligado3Fluxo.setVisible(true);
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
        brancoImagem.setVisible(false);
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

    circuloDesligado2Controle.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        controleTemporario = 1;
        circuloLigado1Controle.setVisible(false);
        circuloDesligado1Controle.setVisible(true);
        circuloLigado2Controle.setVisible(true);
        circuloDesligado2Controle.setVisible(false);
        circuloLigado3Controle.setVisible(false);
        circuloDesligado3Controle.setVisible(true);
        circuloDesligado4Controle.setVisible(true);
        circuloLigado4Controle.setVisible(false);
      } // fim do handle
    }); // fim do setOnMouseClicked

    circuloDesligado2Fluxo.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        fluxoTemporario = 1;
        circuloLigado1Fluxo.setVisible(false);
        circuloDesligado1Fluxo.setVisible(true);
        circuloLigado2Fluxo.setVisible(true);
        circuloDesligado2Fluxo.setVisible(false);
        circuloLigado3Fluxo.setVisible(false);
        circuloDesligado3Fluxo.setVisible(true);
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
        brancoImagem.setVisible(false);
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

    circuloDesligado3Controle.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        controleTemporario = 2;
        circuloLigado1Controle.setVisible(false);
        circuloDesligado1Controle.setVisible(true);
        circuloLigado2Controle.setVisible(false);
        circuloDesligado2Controle.setVisible(true);
        circuloLigado3Controle.setVisible(true);
        circuloDesligado3Controle.setVisible(false);
        circuloLigado4Controle.setVisible(false);
        circuloDesligado4Controle.setVisible(true);
      } // fim do handle
    }); // fim do setOnMouseClicked

    circuloDesligado3Fluxo.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        fluxoTemporario = 2;
        circuloLigado1Fluxo.setVisible(false);
        circuloDesligado1Fluxo.setVisible(true);
        circuloLigado2Fluxo.setVisible(false);
        circuloDesligado2Fluxo.setVisible(true);
        circuloLigado3Fluxo.setVisible(true);
        circuloDesligado3Fluxo.setVisible(false);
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

    circuloDesligado4Controle.setOnMouseClicked(new EventHandler<MouseEvent>() {
      @Override
      public void handle(MouseEvent event) {
        controleTemporario = 3;
        circuloLigado1Controle.setVisible(false);
        circuloDesligado1Controle.setVisible(true);
        circuloLigado2Controle.setVisible(false);
        circuloDesligado2Controle.setVisible(true);
        circuloLigado3Controle.setVisible(false);
        circuloDesligado3Controle.setVisible(true);
        circuloLigado4Controle.setVisible(true);
        circuloDesligado4Controle.setVisible(false);
      } // fim do handle
    }); // fim do setOnMouseClicked

    raiz.getChildren().add(escolha);
    raiz.getChildren().add(enquadramento);
    raiz.getChildren().add(controle);
    raiz.getChildren().add(erro);
    raiz.getChildren().add(fluxo);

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


    listView = new ListView<>(CamadaEnlaceDadosHost1.temporizadores);
    listView.setCellFactory(param -> new ListCell<Temporizador>() {
      @Override
      protected void updateItem(Temporizador temporizador, boolean vazio) {
        super.updateItem(temporizador, vazio);
        if (vazio || temporizador == null) {
          setText(null);
          setGraphic(null);
        } else {
          Text idTexto = new Text("ID: " + temporizador.getId());
          Text temporizadorTexto = new Text();
          temporizadorTexto.textProperty().bind(temporizador.tempoStringPropriedade());

          temporizador.estadoPropriedade()
              .addListener((obs, oldState, novoEstado) -> updateTextColor(temporizadorTexto, novoEstado));
          updateTextColor(temporizadorTexto, temporizador.estadoPropriedade().get());

          VBox vbox = new VBox(idTexto, temporizadorTexto);
          setGraphic(vbox);
        } // fim do if
      } // fim do metodo updateItem

      private void updateTextColor(Text temporizadorTexto, Temporizador.Estado estado) {
        switch (estado) {
          case RODANDO:
            temporizadorTexto.setFill(Color.BLACK);
            break;
          case CONFIRMACAO_POSITIVA:
            temporizadorTexto.setFill(Color.GREEN);
            break;
          case CONFIRMACAO_NEGATIVA:
            temporizadorTexto.setFill(Color.RED);
            break;
          case EXPIRADO:
            temporizadorTexto.setFill(Color.GRAY);
            break;
        } // fim do switch
      } // fim do metodo updateTextColor
    }); // fim do setCellFactory

    VBox layout = new VBox(10, listView);
    Scene scene = new Scene(layout, 500, 400);

    Stage primaryStage = new Stage();
    primaryStage.setAlwaysOnTop(true);
    primaryStage.setResizable(false);
    primaryStage.setTitle("Temporizadores");
    primaryStage.setScene(scene);
    primaryStage.show();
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
