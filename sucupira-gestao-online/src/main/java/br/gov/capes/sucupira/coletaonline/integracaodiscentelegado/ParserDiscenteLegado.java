package br.gov.capes.sucupira.coletaonline.integracaodiscentelegado;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.discentelegado.dominio.DiscenteLegado;
import br.gov.capes.discentelegado.dominio.DiscenteSituacaoLegado;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class ParserDiscenteLegado {
	
	public static DiscenteLegado parse(Discente discente, Boolean programaEmRede){
		DiscenteLegado s = new DiscenteLegado();
		
		s.setId(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado() != null ? discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado() : 0 );
		s.setIdRelacionamento(discente.getRelacionamentoPessoa().getId());
		s.setIdPrograma(discente.getPrograma().getId());
		s.setDataMatricula(discente.getDataMatricula());
		s.setTipoCurso(getTipoCursoByDiscente(discente, programaEmRede));
		
		s.setSituacao(new DiscenteSituacaoLegado());
		s.setSituacao(sucupiraDiscenteSituacaoCursoToLegado(discente.getSituacaoAtual()));
		s.getSituacao().setIdDiscente(s.getId());
		
		s.setNivel(getNivelByNivelSucupira(discente.getGrauAcademico()));
		s.setEstagio(getEstagioBySituacaoSucupira(discente.getSituacaoAtual().getDiscenteSituacao()));
		s.setVinculoEmpregaticio(null);
		s.setPrevisaoConclusao(null);
		s.setEvidenciaAlteracao(discente.getEvidenciaAlteracao());
		s.setDhUltimaAlteracao(discente.getDhUltimaAlteracao());
		s.setDsUsuarioUltimaAlteracao(discente.getDsUsuarioUltimaAlteracao());
		
		return s;
	}
	
	/**
	 * Retorna o tipo de curso associado ao Discente de acordo com o Discente no Sucupira
	 * 
	 * @param discente
	 * @param programaEmRede
	 * @return
	 */
	private static final Character getTipoCursoByDiscente(Discente discente, boolean programaEmRede){
		if(programaEmRede)
			return 'A';
		else if(!ValidatorUtil.isEmpty(discente.getMinterDinter()))
			return 'I';
		else
			return 'R';
	}
	
	/**
	 * Retorna o estágio do Discente de acordo com a situação
	 * 
	 * @param discenteSituacao
	 * @return
	 */
	private static final Character getEstagioBySituacaoSucupira(DiscenteSituacao discenteSituacao){
		if(discenteSituacao.isMudancaComDefesa() || discenteSituacao.isTitulado())
			return 'T';
		else if(discenteSituacao.isMudancaSemDefesa())
			return 'C';
		else
			return 'I';
	}
	
	/**
	 * Retorna o nível acadêmico de ensino 
	 * 
	 * @param nivel
	 * @return
	 */
	private static final Character getNivelByNivelSucupira(GrauAcademico nivel){
		if(nivel.isMestradoAcademico())
			return 'M';
		else if(nivel.isMestradoProfissional())
			return 'F';
		else if(nivel.isDoutorado())
			return 'D';
		else if (nivel.isDoutoradoProfissional())
			return 'R';
		else
			return null;
	}
	
	private static DiscenteSituacaoLegado sucupiraDiscenteSituacaoCursoToLegado(DiscenteSituacaoCurso situacaoDiscente){
		DiscenteSituacaoLegado s = new DiscenteSituacaoLegado();
		
		s.setId(situacaoDiscente.getIdSituacaoLegado());
		s.setIdDiscente(situacaoDiscente.getDiscente().getAssociacaoIesDiscenteAtual().getIdDiscenteLegado() != null ? situacaoDiscente.getDiscente().getAssociacaoIesDiscenteAtual().getIdDiscenteLegado() : 0);
		s.setSituacao(getSituacaoBySituacaoSucupira(situacaoDiscente.getDiscenteSituacao()));
		s.setDataSituacao(situacaoDiscente.getData());
		s.setEvidenciaAlteracao(situacaoDiscente.getDsEvidenciaAlteracao());
		s.setDhUltimaAlteracao(situacaoDiscente.getDhUltimaAlteracao());
		s.setDsUsuarioUltimaAlteracao(situacaoDiscente.getDsUsuarioUltimaAlteracao());
		
		return s;
	}
	
	/**
	 * Retorna a situação atual do Discente
	 * 
	 * @param situacaoDiscente
	 * @return
	 */
	private static final Character getSituacaoBySituacaoSucupira(DiscenteSituacao situacaoDiscente){
		if(situacaoDiscente.isMatriculado())
			return DiscenteSituacaoLegado.ATIVO;
		else if(situacaoDiscente.isDesligado())
			return DiscenteSituacaoLegado.DESLIGADO;
		else if(situacaoDiscente.isTitulado() || situacaoDiscente.isMudancaComDefesa() || situacaoDiscente.isMudancaSemDefesa())
			return DiscenteSituacaoLegado.TITULADO;
		else if(situacaoDiscente.isAbandonado())
			return DiscenteSituacaoLegado.CANCELADO;
		else
			return null;
	}
	
}