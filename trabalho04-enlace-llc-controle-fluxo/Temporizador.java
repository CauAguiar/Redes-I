/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 30/05/2024
* Ultima alteracao.: 19/06/2024
* Nome.............: Temporizador.java
* Funcao...........: Classe que implementa um temporizador para o controle de tempo de envio de pacotes.
*************************************************************** */

import javafx.application.Platform;
import javafx.beans.property.*;

import java.util.TimerTask;
import java.util.concurrent.CompletableFuture;

public class Temporizador {
  /* ***************************************************************
  * Metodo: Estado
  * Funcao: Enum que representa o estado do temporizador
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public enum Estado {
    RODANDO, CONFIRMACAO_POSITIVA, CONFIRMACAO_NEGATIVA, EXPIRADO
  } // fim do enum Estado

  private final String id;
  private int segundos;
  private final StringProperty tempoString;
  private final ObjectProperty<Estado> estado;
  private final java.util.Timer temporizador;
  private boolean estaRodando;
  private final CompletableFuture<Estado> conclusaoFutura;

  /* ***************************************************************
  * Metodo: Temporizador
  * Funcao: Construtor da classe Temporizador
  * Parametros: String id, int segundos
  * Retorno: void
  *************************************************************** */
  public Temporizador(String id, int segundos) {
    this.id = id;
    this.segundos = segundos;
    this.tempoString = new SimpleStringProperty(formatarTempo(segundos));
    this.estado = new SimpleObjectProperty<>(Estado.RODANDO);
    this.temporizador = new java.util.Timer();
    this.estaRodando = false;
    this.conclusaoFutura = new CompletableFuture<>();
  } // fim do construtor Temporizador

  /* ***************************************************************
  * Metodo: getId
  * Funcao: Retorna o id do temporizador
  * Parametros: void
  * Retorno: String
  *************************************************************** */
  public String getId() {
    return id;
  } // fim do metodo getId

  /* ***************************************************************
  * Metodo: getEstado
  * Funcao: Retorna o estado do temporizador
  * Parametros: void
  * Retorno: String
  *************************************************************** */
  public String getEstado() {
    if (estado.get() == Estado.RODANDO) {
      return "RODANDO";
    } else if (estado.get() == Estado.CONFIRMACAO_POSITIVA) {
      return "CONFIRMACAO_POSITIVA";
    } else if (estado.get() == Estado.CONFIRMACAO_NEGATIVA) {
      return "CONFIRMACAO_NEGATIVA";
    } else if (estado.get() == Estado.EXPIRADO) {
      return "EXPIRADO";
    } else
    return "DESCONHECIDO";
  } // fim do metodo getEstado

  /* ***************************************************************
  * Metodo: tempoStringPropriedade
  * Funcao: Retorna a propriedade do tempo do temporizador
  * Parametros: void
  * Retorno: StringProperty
  *************************************************************** */
  public StringProperty tempoStringPropriedade() {
    return tempoString;
  } // fim do metodo tempoStringPropriedade

  /* ***************************************************************
  * Metodo: estadoPropriedade
  * Funcao: Retorna a propriedade do estado do temporizador
  * Parametros: void
  * Retorno: ObjectProperty<Estado>
  *************************************************************** */
  public ObjectProperty<Estado> estadoPropriedade() {
    return estado;
  } // fim do metodo estadoPropriedade

  /* ***************************************************************
  * Metodo: getConclusaoFutura
  * Funcao: Retorna a conclusao futura do temporizador
  * Parametros: void
  * Retorno: CompletableFuture<Estado>
  *************************************************************** */
  public CompletableFuture<Estado> getConclusaoFutura() {
    return conclusaoFutura;
  } // fim do metodo getConclusaoFutura

  /* ***************************************************************
  * Metodo: start
  * Funcao: Inicia o temporizador
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public void start() {
    if (!estaRodando) {
      estaRodando = true;
      temporizador.scheduleAtFixedRate(new TimerTask() {
        @Override
        public void run() {
          Platform.runLater(() -> {
            if (segundos > 0) {
              segundos--;
              tempoString.set(formatarTempo(segundos));
            } else {
              parar();
              tempoString.set("00:00");
              estado.set(Estado.EXPIRADO);
              conclusaoFutura.complete(Estado.EXPIRADO);
            } // fim do if
          }); // fim do metodo runLater
        } // fim do metodo run
      }, 1000, 1000);
    } // fim do if
  } // fim do metodo start

  /* ***************************************************************
  * Metodo: parar
  * Funcao: Para o temporizador
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public void parar() {
    estaRodando = false;
    temporizador.cancel();
  } // fim do metodo parar

  /* ***************************************************************
  * Metodo: confirmarPositivo
  * Funcao: Confirma que o temporizador foi positivo
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public void confirmarPositivo() {
    if (estado.get() == Estado.EXPIRADO || estado.get() == Estado.CONFIRMACAO_POSITIVA
        || estado.get() == Estado.CONFIRMACAO_NEGATIVA) {
      return;
    } // fim do if
    parar();
    estado.set(Estado.CONFIRMACAO_POSITIVA);
    conclusaoFutura.complete(Estado.CONFIRMACAO_POSITIVA);
  } // fim do metodo confirmarPositivo

  /* ***************************************************************
  * Metodo: confirmarNegativo
  * Funcao: Confirma que o temporizador foi negativo
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public void confirmarNegativo() {
    parar();
    estado.set(Estado.CONFIRMACAO_NEGATIVA);
    conclusaoFutura.complete(Estado.CONFIRMACAO_NEGATIVA);
  } // fim do metodo confirmarNegativo

  /* ***************************************************************
  * Metodo: formatarTempo
  * Funcao: Formata o tempo
  * Parametros: int totalSegundos
  * Retorno: String
  *************************************************************** */
  private String formatarTempo(int totalSegundos) {
    int minutos = totalSegundos / 60;
    int segundos = totalSegundos % 60;
    return String.format("%02d:%02d", minutos, segundos);
  } // fim do metodo formatarTempo
} // fim da classe Temporizador
