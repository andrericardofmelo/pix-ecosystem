package br.com.pix.common.iso;

import br.com.pix.common.spi.PaymentPriority;
import br.com.pix.common.spi.SpiChannel;

import java.math.BigDecimal;

/** Fabrica XML simplificado alinhado ao catalogo SPI (pacs.* / pibr.*). */
public final class Iso20022MessageFactory {

    private Iso20022MessageFactory() {
    }

    public static String pacs008(String msgId, String endToEndId, String debtorIspb, String creditorIspb,
                                 BigDecimal amount, PaymentPriority priority) {
        String priorityCode = priority.name();
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <Envelope>
                  <AppHdr><MsgDefIdr>pacs.008</MsgDefIdr><BizMsgIdr>%s</BizMsgIdr></AppHdr>
                  <Document>
                    <FIToFICstmrCdtTrf>
                      <GrpHdr><MsgId>%s</MsgId><NbOfTxs>1</NbOfTxs></GrpHdr>
                      <CdtTrfTxInf>
                        <PmtId><EndToEndId>%s</EndToEndId></PmtId>
                        <IntrBkSttlmAmt Ccy="BRL">%s</IntrBkSttlmAmt>
                        <DbtrAgt><FinInstnId><Othr><Id>%s</Id></Othr></FinInstnId></DbtrAgt>
                        <CdtrAgt><FinInstnId><Othr><Id>%s</Id></Othr></FinInstnId></CdtrAgt>
                        <SplmtryData><Envlp><tipoPrioridadePagamento>%s</tipoPrioridadePagamento></Envlp></SplmtryData>
                      </CdtTrfTxInf>
                    </FIToFICstmrCdtTrf>
                  </Document>
                </Envelope>
                """.formatted(msgId, msgId, endToEndId, amount.toPlainString(), debtorIspb, creditorIspb, priorityCode)
                .trim();
    }

    public static String pacs002Accepted(String msgId, String originalEndToEndId, SpiChannel channel) {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <Envelope>
                  <AppHdr><MsgDefIdr>pacs.002</MsgDefIdr><BizMsgIdr>%s</BizMsgIdr></AppHdr>
                  <Document>
                    <FIToFIPmtStsRpt>
                      <GrpHdr><MsgId>%s</MsgId></GrpHdr>
                      <TxInfAndSts>
                        <OrgnlEndToEndId>%s</OrgnlEndToEndId>
                        <TxSts>ACSP</TxSts>
                        <SplmtryData><Envlp><canal>%s</canal></Envlp></SplmtryData>
                      </TxInfAndSts>
                    </FIToFIPmtStsRpt>
                  </Document>
                </Envelope>
                """.formatted(msgId, msgId, originalEndToEndId, channel.name()).trim();
    }

    public static String pacs004Refund(String msgId, String endToEndId, String originalEndToEndId, BigDecimal amount) {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <Envelope>
                  <AppHdr><MsgDefIdr>pacs.004</MsgDefIdr><BizMsgIdr>%s</BizMsgIdr></AppHdr>
                  <Document>
                    <PmtRtr>
                      <GrpHdr><MsgId>%s</MsgId></GrpHdr>
                      <TxInf>
                        <RtrId>%s</RtrId>
                        <OrgnlEndToEndId>%s</OrgnlEndToEndId>
                        <RtrdIntrBkSttlmAmt Ccy="BRL">%s</RtrdIntrBkSttlmAmt>
                        <RtrRsnInf><Rsn><Cd>FR01</Cd></Rsn></RtrRsnInf>
                      </TxInf>
                    </PmtRtr>
                  </Document>
                </Envelope>
                """.formatted(msgId, msgId, endToEndId, originalEndToEndId, amount.toPlainString()).trim();
    }

    public static String pibr001(String msgId) {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <Envelope>
                  <AppHdr><MsgDefIdr>pibr.001</MsgDefIdr><BizMsgIdr>%s</BizMsgIdr></AppHdr>
                  <Document><EchoTxInf><MsgId>%s</MsgId></EchoTxInf></Document>
                </Envelope>
                """.formatted(msgId, msgId).trim();
    }

    public static String pibr002(String msgId, String echoMsgId) {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <Envelope>
                  <AppHdr><MsgDefIdr>pibr.002</MsgDefIdr><BizMsgIdr>%s</BizMsgIdr></AppHdr>
                  <Document><EchoTxInf><MsgId>%s</MsgId></EchoTxInf></Document>
                </Envelope>
                """.formatted(msgId, echoMsgId).trim();
    }

    public static String extractMessageType(String xml) {
        int start = xml.indexOf("<MsgDefIdr>");
        if (start < 0) {
            return "unknown";
        }
        start += "<MsgDefIdr>".length();
        int end = xml.indexOf("</MsgDefIdr>", start);
        return end > start ? xml.substring(start, end) : "unknown";
    }

    public static String extractEndToEndId(String xml) {
        int start = xml.indexOf("<EndToEndId>");
        if (start < 0) {
            return null;
        }
        start += "<EndToEndId>".length();
        int end = xml.indexOf("</EndToEndId>", start);
        return end > start ? xml.substring(start, end) : null;
    }
}