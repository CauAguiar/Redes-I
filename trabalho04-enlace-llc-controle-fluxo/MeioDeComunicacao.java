/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 19/06/2024
* Nome.............: MeioDeComunicacao.java
* Funcao...........: Classe que simula o meio de comunicacao entre o transmissor e o receptor.
*************************************************************** */

import java.util.concurrent.Semaphore;

public class MeioDeComunicacao {
  static CamadaFisicaHost2 cfr;
  static int fluxoBrutoDeBitsPontoB[];
  static int fluxoBrutoDeBitsPontoA[];
  static Semaphore semaforoTransmissao = new Semaphore(0);
  static Semaphore controleDoMeio = new Semaphore(1);
  static int tipoDeDeteccaoDeErro;
  static double probabilidade;

  /* ***************************************************************
  * Metodo: comecar
  * Funcao: Metodo que inicia a thread do meio de comunicacao
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public void comecar() {
    if(cfr == null){
      AnimacaoFluxoDeBits.ocorreuErro = false;
    }
    // Inicializa o vetor de bits do ponto B com o mesmo tamanho do ponto A
    fluxoBrutoDeBitsPontoB = new int[fluxoBrutoDeBitsPontoA.length];

    semaforoTransmissao = new Semaphore(0);
    // Inicia a animacao do fluxo de bits do ponto A para o B
    AnimacaoFluxoDeBits.iniciarAnimacao(fluxoBrutoDeBitsPontoA);

    semaforoTransmissao.acquireUninterruptibly();

    // Coloquei para ocorrer o erro ja durante a animacao visual na classe AnimacaoFluxoDeBits!!!!!!!!!!!!!!!!!!!!!!!!!!!!!

    // Instancia a camada fisica receptora e passa o fluxo B pelo metodo
    if(cfr == null){
      cfr = new CamadaFisicaHost2();
    }
    cfr.camadaFisicaReceptora(fluxoBrutoDeBitsPontoB);
  } // fim do metodo comecar

  /* ***************************************************************
  * Metodo: meioDeComunicacao
  * Funcao: Metodo que recebe o fluxo de bits do transmissor e inicia a thread do meio de comunicacao
  * Parametros: int[] fluxoBrutoDeBits
  * Retorno: void
  *************************************************************** */
  public void meioDeComunicacao(int[] fluxoBrutoDeBits) {
    fluxoBrutoDeBitsPontoA = fluxoBrutoDeBits;
    comecar();
  }// fim do metodo meioDeComunicacao


  /* ***************************************************************
  * Metodo: meioDeComunicacaoAck
  * Funcao: Metodo que recebe o fluxo de bits do transmissor e inicia a thread do meio de comunicacao
  * Parametros: int[] fluxoBrutoDeBits
  * Retorno: void
  *************************************************************** */
  public static void meioDeComunicacaoAck (int[] fluxoBrutoDeBits){
    fluxoBrutoDeBitsPontoA = fluxoBrutoDeBits;

    fluxoBrutoDeBitsPontoB = new int[fluxoBrutoDeBitsPontoA.length];

    semaforoTransmissao = new Semaphore(0);
    // Inicia a animacao do fluxo de bits do ponto B para o A
    AnimacaoFluxoDeBits.iniciarAnimacaoReversa(fluxoBrutoDeBitsPontoA);

    semaforoTransmissao.acquireUninterruptibly();
    CamadaFisicaHost1.camadaFisicaReceptoraAck(fluxoBrutoDeBitsPontoB);
  }// fim do metodo meioDeComunicacaoAck
} // fim da classe MeioDeComunicacao
