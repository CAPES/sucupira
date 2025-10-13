package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.List;
import java.util.concurrent.Future;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.report.pdf.SucupiraPdfReportIText;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteProducaoRelatorioDtoDao;
import br.gov.capes.sucupira.coletaonline.relatorios.util.DadosGeraisRelatorioDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.util.ParticipanteProducaoRelatorioDto;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que cuida da geração do relatório de produções do participante externo
 * @author Jusabe Samuel
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelatorioParticipanteProducao extends ProcessadorSucupira {
	
	@Inject
	private ParticipanteProducaoRelatorioDtoDao participanteProducaoRelatorioDtoDao;
	
	/**
	 * Método responsável por gerar o relatório de Participantes e suas Produções
	 * @param idIes
	 * @param idPrograma
	 * @param ano
	 * @param participantes
	 * @return
	 * @throws Exception
	 */
	@Asynchronous
	public Future<SucupiraTempFile> gerar(long idInstituicao, long idPrograma, int ano, long idTipoParticipacao) throws Exception {
		
		SucupiraPdfReportIText relatorio = new SucupiraPdfReportIText("Relatório de Produção dos Participantes Externos");
		
		DadosGeraisRelatorioDTO dadosGerais = buildDadosGerais(idInstituicao, idPrograma, ano);
		relatorio.addSubRelatorio(dadosGerais);
		
		List<ParticipanteProducaoRelatorioDto> participantes = participanteProducaoRelatorioDtoDao.findParticipantesExternos(idInstituicao, idPrograma, ano, idTipoParticipacao);
		participanteProducaoRelatorioDtoDao.fillProducoesParticipantesExternos(idInstituicao, idPrograma, ano, participantes);
		relatorio.addSubRelatorio(participantes);
		
		return new AsyncResult<SucupiraTempFile>(relatorio.finish());
	}
	
	/**
	 * Responsável por montar os dados gerais do relatório
	 */
	private DadosGeraisRelatorioDTO buildDadosGerais(long idInstituicao, long idPrograma, int ano) {
		InstituicaoEnsino ies = getDao(InstituicaoEnsinoDao.class).findByIdInstituicaoEnsino(idInstituicao);
		Programa programa = getDao(ProgramaDao.class).findNomePrograma(idPrograma);
		
		DadosGeraisRelatorioDTO dadosGerais = new DadosGeraisRelatorioDTO();
		dadosGerais.ano = ano;
		dadosGerais.idPrograma = programa.getId();
		dadosGerais.nomePrograma = programa.getNome();
		dadosGerais.codigoPrograma = programa.getCodigo();
		dadosGerais.idIes = ies.getId();
		dadosGerais.nomeIes = ies.getNmPessoa();
		dadosGerais.siglaIes = ies.getSgInstituicaoEnsino();
		
		return dadosGerais;
	}
	
}
