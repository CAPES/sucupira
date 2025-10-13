package br.gov.capes.sucupira.lattes.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ErrorUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.lattes.dominio.PessoaConsultaLattes;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorLogErroLattes extends ProcessadorSucupira{
	
	private String email;
	
	/**
	 * Consulta o parâmetro que indica se será permitido enviar email de log do lattes.
	 * @return
	 */
	private boolean isParametroPermiteLogLattes(){
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.HABILITA_LOG_ERRO_EMAIL_LATTES);
	}
	
	public void enviarEmailErro(ProgramaInstituicaoEnsino programaIes, PessoaConsultaLattes pessoa, Exception e) {
		if(!isParametroPermiteLogLattes())
			return;
		if(ValidatorUtil.isNotEmpty(email)){
			String assunto = "[ERRO] Processamento de Atualização dos Curriculos Lattes";
			
			String msg = "Programa/IES: " + programaIes.getId() +
					"Instituição de Ensino: " + programaIes.getInstituicaoEnsino().getId() +
					"Programa: " + programaIes.getPrograma().getId();
			
			if(ValidatorUtil.isNotEmpty(pessoa)){
				msg += "ID_PESSOA: " + pessoa.getId() +
					"DOCUMENTO: " + pessoa.getDescricaoDocumentos() +
					"NOME: " + pessoa.getNome();
			}
			
			msg += ErrorUtil.traceHtmlException(e, null, null);
			
			enviarEmail(email, assunto,  msg);
		}
	}
	
	public void enviarEmailIdentificadorLattesIncorreto(PessoaConsultaLattes pessoa, String idLattesErrado, String idLattesCorreto) {
		if(!isParametroPermiteLogLattes())
			return;
		if(ValidatorUtil.isNotEmpty(email)){
			String assunto = "[ERRO] Identificador Lattes Incorreto";
			String msg = "Foi identificado que a pessoa <b>" + pessoa.getNome() + "</b> está cadastrado(a) na Plataforma Sucupira com o identificador Lattes incorreto. <br>" +
					"Atualmente o seu identificador Lattes é <b>" + idLattesErrado + "</b>, quando na verdade o correto deveria ser <b>" + idLattesCorreto + "</b>." +
					"<br><br>Para a correção do identificador Lattes desta pessoa é recomendado que seja executado o script abaixo:<br><br>" +
					"UPDATE CORPORATIVO.IDENTIFICADOR_REGISTRADO SET DS_IDENTIFICADOR_REGISTRADO = '" + idLattesCorreto + 
					"' WHERE ID_TIPO_IDENTIFICADOR = 9 AND DS_IDENTIFICADOR_REGISTRADO = '" + idLattesErrado + "' AND ID_PESSOA = " + pessoa.getId() + ";";
			enviarEmail(email, assunto,  msg);
		}
	}
	
	public void enviarEmailDataNullLattes(PessoaConsultaLattes pessoa, String lattesCorreto) {
		if(!isParametroPermiteLogLattes())
			return;
		if(ValidatorUtil.isNotEmpty(email)){
			String assunto = "[ERRO] NULL - Data Última Atualização Lattes";
			String msg = "Ocorreu um problema interno da Plataforma Lattes onde o serviço para a recuperação da última data de atualiação do Currículo Lattes " +
					"não retorna nenhum valor para a pessoa <b>" + pessoa.getNome() + "</b>, com o identificador Lattes <b>" + lattesCorreto + "</b>.";
			enviarEmail(email, assunto,  msg);
		}
	}
	
	public void enviarEmailUsuarioSemIdentificadorLattes(PessoaConsultaLattes pessoa) {
		if(!isParametroPermiteLogLattes())
			return;
		if(ValidatorUtil.isNotEmpty(email)){
			String assunto = "[DOCENTE - LATTES] Usuário sem Identificador Lattes";
			String msg = "Não foi possível cadastrar o currículo do docente <b>" + pessoa.getNome() + "</b> na Plataforma Sucupira. " +
					"Este problema pode ter ocorrido devido o usuário não possuir Currículo Lattes cadastrado na Plataforma Lattes - CNPq " +
					"ou não possuir Identificador Lattes cadastrado na Plataforma Sucupira. " +
					"Uma forma de resolver esse problema é consultando o currículo do usuário na Plataforma Lattes - CNPq através do link http://lattes.cnpq.br, " +
					"obter o seu identificador lattes e cadastrar/atualizar esse identificador na Plataforma Sucupira através do link http://sadmin.capes.gov.br.";
			enviarEmail(email, assunto,  msg);
		}
	}

	public void setEmail(String email) {
		this.email = email;
	}
	
}