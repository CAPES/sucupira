package br.gov.capes.sucupira.gestaoppg.util;

import java.util.Date;

import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.NaturezaJuridica;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoNaturezaJuridica;
import br.gov.capes.sucupira.gestaoppg.dominio.SolAgenciaFomentoPF;
import br.gov.capes.sucupira.gestaoppg.dominio.SolAgenciaFomentoPJ;

public class HomologarSolicitacaoFinanciadorUtil {
	
	public static SolAgenciaFomentoPJ compararDadosPessoaJuridica(SolAgenciaFomentoPJ dadosSolicitacao, PessoaJuridica dadosReceita, SolAgenciaFomentoPJ dados) {
		
		dados.setDsIdentificadorRegistrado(dadosSolicitacao.getDsIdentificadorRegistrado());
		dados.setTipoIdentificadorRegistrado(dadosSolicitacao.getTipoIdentificadorRegistrado());
		
		dados.setNomePessoa(comparaStrings(dadosSolicitacao.getNomePessoa(), dadosReceita.getNmPessoa()));
		dados.setNomeFantasia(comparaStrings(dadosSolicitacao.getNomeFantasia(), dadosReceita.getNmFantasiaPessoaJuridica()));
		dados.setStatusJuridico(comparaStrings(String.valueOf(dadosSolicitacao.getStatusJuridico()), String.valueOf(dadosReceita.getCsStatusJuridico())).charAt(0));
		dados.setDsEnderecoEletronico(comparaStrings(dadosSolicitacao.getDsEnderecoEletronico(), dadosReceita.getEnderecoUrl() != null ? dadosReceita.getEnderecoUrl().getDsUrl() : null));
		
		dados.setPais(comparaPais(dadosSolicitacao.getPais(), dadosReceita.getPais()));
		
		if (dados.getNaturezaJuridica() == null)
			dados.setNaturezaJuridica(new NaturezaJuridica());
		if (dados.getNaturezaJuridica().getTipoNaturezaJuridica() == null)
			dados.getNaturezaJuridica().setTipoNaturezaJuridica(new TipoNaturezaJuridica());
		
		dados.getNaturezaJuridica().setId(comparaLongs(dadosSolicitacao.getNaturezaJuridica() == null ? null : dadosSolicitacao.getNaturezaJuridica().getId(), dadosReceita.getNaturezaJuridica() == null ? null : dadosSolicitacao.getNaturezaJuridica().getId()));
		dados.getNaturezaJuridica().getTipoNaturezaJuridica().setId(comparaLongs(
				dadosSolicitacao.getNaturezaJuridica() != null && dadosSolicitacao.getNaturezaJuridica().getTipoNaturezaJuridica() != null ? dadosSolicitacao.getNaturezaJuridica().getTipoNaturezaJuridica().getId() : null, 
				dadosReceita.getNaturezaJuridica() != null && dadosReceita.getNaturezaJuridica().getTipoNaturezaJuridica() != null ? dadosReceita.getNaturezaJuridica().getTipoNaturezaJuridica().getId() : null));
		
		return dados;
	}

	public static SolAgenciaFomentoPF compararDadosPessoaFisica(SolAgenciaFomentoPF dadosSolicitacao, PessoaFisica dadosReceita, SolAgenciaFomentoPF dados) {

		dados.setDsIdentificadorRegistrado(dadosSolicitacao.getDsIdentificadorRegistrado());
		dados.setTipoIdentificadorRegistrado(dadosSolicitacao.getTipoIdentificadorRegistrado());
		
		dados.setNomePessoa(comparaStrings(dadosSolicitacao.getNomePessoa(), dadosReceita.getNmPessoa()));
		dados.setDataNascimento(comparaData(dadosSolicitacao.getDataNascimento(), dadosReceita.getDtNascimento()));
		dados.setGenero(comparaStrings(dadosSolicitacao.getGenero(), dadosReceita.getTpGenero()));
		dados.setEmail(comparaStrings(dadosSolicitacao.getEmail(), dadosReceita.getCorreioEletronico() != null ? dadosReceita.getCorreioEletronico().getDsCorreioEletronico() : null));
		
		dados.setPais(comparaPais(dadosSolicitacao.getPais(), dadosReceita.getPais()));
		
		return dados;
	}
	
	private static String comparaStrings(String solicitacao, String receita) {
		
		if (solicitacao == null && receita == null)
			return "";
		
		if ((receita == null || receita.trim().equals("")) && solicitacao != null)
			return solicitacao;

		if ((solicitacao == null || solicitacao.trim().equals("")) && receita != null)
			return receita;
		
		if (receita != null && solicitacao != null && receita.equals(solicitacao))
			return solicitacao;
		
		return "";
	}
	
	private static Long comparaLongs(Long solicitacao, Long receita) {
		
		if (ValidatorUtil.isEmpty(solicitacao) && ValidatorUtil.isEmpty(receita))
			return 0l;
		
		if (ValidatorUtil.isEmpty(receita) && ValidatorUtil.isNotEmpty(solicitacao))
			return solicitacao;
		
		if (ValidatorUtil.isNotEmpty(receita) && ValidatorUtil.isEmpty(solicitacao))
			return receita;
			
		if (ValidatorUtil.isNotEmpty(receita) && ValidatorUtil.isNotEmpty(solicitacao) && receita == solicitacao)
			return solicitacao;
		
		return 0l;
	}
	
	private static Pais comparaPais(Pais solicitacao, Pais receita) {
		
		if (ValidatorUtil.isEmpty(solicitacao) && ValidatorUtil.isEmpty(receita))
			return new Pais();
		
		if (ValidatorUtil.isEmpty(receita) && ValidatorUtil.isNotEmpty(solicitacao))
			return solicitacao;
		
		if (ValidatorUtil.isNotEmpty(receita) && ValidatorUtil.isEmpty(solicitacao))
			return receita;
			
		if (ValidatorUtil.isNotEmpty(receita) && ValidatorUtil.isNotEmpty(solicitacao) && receita.getId() == solicitacao.getId())
			return solicitacao;
		
		return new Pais();
		
	}
	
	private static Date comparaData(Date solicitacao, Date receita) {
		
		if (ValidatorUtil.isEmpty(solicitacao) && ValidatorUtil.isEmpty(receita))
			return null;
		
		if (ValidatorUtil.isEmpty(receita) && ValidatorUtil.isNotEmpty(solicitacao))
			return solicitacao;
		
		if (ValidatorUtil.isNotEmpty(receita) && ValidatorUtil.isEmpty(solicitacao))
			return receita;
			
		if (ValidatorUtil.isNotEmpty(receita) && ValidatorUtil.isNotEmpty(solicitacao) && CalendarUtil.equals(solicitacao, receita, true))
			return solicitacao;
		
		return null;
		
	}
		
}
