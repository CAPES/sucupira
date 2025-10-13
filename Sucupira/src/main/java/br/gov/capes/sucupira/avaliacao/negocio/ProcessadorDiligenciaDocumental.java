package br.gov.capes.sucupira.avaliacao.negocio;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.avaliacao.dao.SubDiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;

@Stateless
public class ProcessadorDiligenciaDocumental extends ProcessadorSubDiligencia {
	
	public void responder(SubDiligencia subDiligencia, AbstractDiligencia diligencia, long moduloAtual) throws SQLException, ArqException{
		validar(subDiligencia);
		
		for (Arquivo arquivo : subDiligencia.getDocumentosAdicionados()){
			if (arquivo.getId() == 0)
				processadorDiligenciaDocumento.cadastrar(subDiligencia, arquivo, TipoDocumento.OUTROS_DOCUMENTOS_PROPOSTA, false);
		}
		if (ValidatorUtil.isNotEmpty(subDiligencia.getDocumentosRemovidos()))
			for (Arquivo arquivo : subDiligencia.getDocumentosRemovidos())
				processadorDiligenciaDocumento.remover(subDiligencia, arquivo);
		
		atualizarSituacaoSubDiligencia(subDiligencia, diligencia, TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_PROREITOR, moduloAtual);
		
	}
	
	public void chancelar(SubDiligencia subDiligencia, AbstractDiligencia diligencia, long moduloAtual) throws DAOException, NegocioException, SQLException, IOException{
		validarChancela(diligencia);
		
		atualizarSituacaoSubDiligencia(subDiligencia, diligencia, TipoSituacaoSubDiligencia.HOMOLOGADO_COORD_AREA, moduloAtual);
		dao.updateField(SubDiligencia.class, subDiligencia.getId(), "dataFim", new Date());
		
		List<SubDiligencia> subdiligencias = getDao(SubDiligenciaDao.class).findSubDiligenciaByDiligenciaTipoSubDiligencia(diligencia.getDiligencia().getId(), null, null);
		boolean finalizarDiligencia = true;
		for(SubDiligencia sub : subdiligencias){
			if (!sub.equals(subDiligencia) 
					&& !sub.getSituacaoSubDiligencia().getTipo().isDiligenciaRespondida()
					&& !sub.getSituacaoSubDiligencia().getTipo().isHomologadoCoordenadorArea()
					&& !sub.getSituacaoSubDiligencia().getTipo().isRecusada())
				finalizarDiligencia = false;
		}
		
		if (finalizarDiligencia){
			getGenericDao().updateField(Diligencia.class, diligencia.getDiligencia().getId(), "statusDiligencia", Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA);
			processadorDiligencia.alterarSituacaoProposta(diligencia);
		}
		
	}
	
	public void retornar(SubDiligencia subDiligencia, AbstractDiligencia diligencia, long moduloAtual) throws DAOException, NegocioException, SQLException {
		
		atualizarSituacaoSubDiligencia(subDiligencia, diligencia, TipoSituacaoSubDiligencia.RETORNADA_COORD_AREA, moduloAtual);
	}
	
	/**
	 * Método responsável pela validação de chancela de diligência
	 * 
	 * @param diligencia
	 * @throws DAOException
	 */
	private void validarChancela(AbstractDiligencia diligencia) throws DAOException{
		
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (diligencia.isDiligenciaProposta()){
			if (!((DiligenciaProposta) diligencia).getProposta().getSituacao().getTipo().isEmDiligencia())
				lista.addErro("A proposta associada a diligência não está na situação apropriada para a chancela.");
		}
		
		if (diligencia.getDiligencia().isDiligenciaFinalizada())
			lista.addErro("A Diligência já foi finalizada.");
		
	}
	
	private void validar(SubDiligencia subDiligencia) throws NegocioException{
		
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (ValidatorUtil.isEmpty(subDiligencia.getDocumentosAdicionados()))
			lista.addErro("É necessário informar ao menos um documento para responder uma diligência do tipo documental.");
		
		if (ValidatorUtil.isEmpty(subDiligencia.getDiligencia().getJustificativa())){
			lista.addErro("É necessário preencher o campo 'Observação' para responder uma diligência do tipo documental.");
			if((subDiligencia.getDiligencia().getJustificativa().replaceAll("\\n|\\r", "")).length() > 4000)
				lista.addErro(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES,"Observação",4000);
		}
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
		
	}
	
}