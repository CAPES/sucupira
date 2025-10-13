package br.gov.capes.sucupira.coletaonline.validador;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.Date;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.VinculoEmpregoDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaDao;
import br.gov.capes.sucupira.coletaonline.dao.TurmaDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.jsf.ColetaHelper;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaTipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;

@Named
public class TurmaValidador {
	
	@Inject
	private ProgramaMinterDinterDao minterDinterDao;
	
	@Inject
	private VinculoEmpregoDao vinculoDao;
	
	@Inject
	private ProgramaTipoRegimeLetivoDao regimeLetivoDao;
	
	@Inject
	private TurmaDao turmaDao;
	
	@Inject
	private ColetaHelper coletaHelper;
	
	@Inject
	private DisciplinaDao disciplinaDao;
	
	public void validaDadosObrigatorios(Turma obj, List<Curso> cursosSelecionados) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(obj.getRegimeLetivo()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Período");
		
		if(ValidatorUtil.isEmpty(obj.getAno()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Ano Base");
		
		if(ValidatorUtil.isEmpty(obj.getDisciplina()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Disciplina");
		
		if(ValidatorUtil.isEmpty(obj.getDocentesTurma()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Corpo Docente");
		
		if(!ValidatorUtil.validateMaxCaracteres(obj.getNome().trim(), 255, "Nome", null))
			lista.addErro(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Nome", 255);
		
		ProgramaMinterDinter minterDinterAtual = null;
		if(obj.getId() > 0){
			minterDinterAtual = minterDinterDao.findByTurma(obj.getId());
		}
		
		if (ValidatorUtil.isNotEmpty(obj.getMinterDinter()) && ValidatorUtil.isNotEmpty(minterDinterAtual)){
			if(!obj.getMinterDinter().equals(minterDinterAtual)){
				Date dataAtual = CalendarUtil.descartarHoras(new Date());
				ProgramaMinterDinter progMD = minterDinterDao.findByPrimaryKey(obj.getMinterDinter());
				if(progMD.getFim() != null &&  progMD.getFim().before(dataAtual)){
					lista.addErro("A Proposta Minter/Dinter selecionada já foi encerrada.");
				}
			}
		}
		
		if(!isEmpty(obj.getDisciplina())){
			
			if(obj.getDisciplina().getCreditos() !=0){
				for (DocenteTurma dc : obj.getDocentesTurma()){
					if(dc.getCargaHoraria() == 0){
						lista.addErro("Não é possível cadastrar um docente com carga horária igual a zero em disciplinas que possuem crédito maior que zero.");
						break;
					}
				}
			}
			
			if(cursosSelecionados.isEmpty())
				lista.addErro("A turma não possui curso associado.");
			else{
				if(obj.getCargaHorariaDocentes() != cursosSelecionados.get(0).getCargaHoraria(obj.getDisciplina().getCreditos()))
					lista.addErro("O somatório da carga horária dos docentes é diferente da carga horária do curso.");
			}
		}
		
		
		int contResponsavel = 0;
		for(DocenteTurma dt : obj.getDocentesTurma()){
			if(dt.isInResponsavel())
				contResponsavel++;
		}
		
		if(contResponsavel > 1)
			lista.addErro("É permitido apenas um docente como responsável.");
		else if (contResponsavel < 1)
			lista.addErro("Deve ser indicado um docente como responsável.");
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	public ListaMensagemNegocio validaAddDocente(DocenteTurma docenteTurma, Turma obj, long idPrograma) {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(docenteTurma.getCategoria() == null || docenteTurma.getCategoria().getId() == 0) {			
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Categoria");
		} else if(ValidatorUtil.isEmpty(docenteTurma.getIdPessoaSelecionada())) {
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome do Membro");
		}

		if(docenteTurma.getCategoria().isDocente()){
			
			Docente doc = turmaDao.findByPrimaryKey(Docente.class, docenteTurma.getIdPessoaSelecionada());
			doc.setVinculoAtual(vinculoDao.findByRelPessoaPrograma(doc.getRelacionamentoPessoa().getId(), idPrograma));
			
			if(!ValidatorUtil.isEmpty(doc.getVinculoAtual()) && !ValidatorUtil.isEmpty(obj.getAno()) && !ValidatorUtil.isEmpty(doc.getVinculoAtual().getDataFim()) ){
				if(CalendarUtil.getAno(doc.getVinculoAtual().getDataFim()) < obj.getAno()){
					lista.addErro("O docente não possui vínculo ativo no programa.");
				}
			}
			docenteTurma.setRelacionamento(doc.getRelacionamentoPessoa());
			docenteTurma.setDocente(doc);
			docenteTurma.setDiscente(null);
			docenteTurma.setPartExterno(null);
            docenteTurma.setPosDoc(null);
            docenteTurma.setEgresso(null);
			
		}else if(docenteTurma.getCategoria().isDiscente()){
			
			Discente dis = turmaDao.findByPrimaryKey(Discente.class, docenteTurma.getIdPessoaSelecionada());
			
			if(dis.getSituacaoAtual().getDiscenteSituacao().isTitulado()) {
				lista.addErro("O Discente não pode ser docente da turma, pois já está titulado.");
			}
			
			docenteTurma.setRelacionamento(dis.getRelacionamentoPessoa());
			docenteTurma.setDocente(null);
			docenteTurma.setDiscente(dis);
			docenteTurma.setPartExterno(null);
            docenteTurma.setPosDoc(null);
            docenteTurma.setEgresso(null);
			
		}else if(docenteTurma.getCategoria().isParticipanteExterno()){
			
			ParticipanteProgramaIes ppies = turmaDao.findByPrimaryKey(ParticipanteProgramaIes.class, docenteTurma.getIdPessoaSelecionada());
			
			docenteTurma.setRelacionamento(ppies.getRelacionamentoPessoa());
			docenteTurma.setDocente(null);
			docenteTurma.setDiscente(null);
			docenteTurma.setPartExterno(ppies);
            docenteTurma.setPosDoc(null);
            docenteTurma.setEgresso(null);
			
		} else if(docenteTurma.getCategoria().isPosDoc()){

            PosDoc posDoc = turmaDao.findByPrimaryKey(PosDoc.class, docenteTurma.getIdPessoaSelecionada());

            docenteTurma.setRelacionamento(posDoc.getRelacionamentoPessoa());
            docenteTurma.setDocente(null);
            docenteTurma.setDiscente(null);
            docenteTurma.setPartExterno(null);
            docenteTurma.setPosDoc(posDoc);
            docenteTurma.setEgresso(null);


        } else if(docenteTurma.getCategoria().isEgresso()){

            Egresso egresso = turmaDao.findByPrimaryKey(Egresso.class, docenteTurma.getIdPessoaSelecionada());

            docenteTurma.setRelacionamento(egresso.getRelacionamentoPessoa());
            docenteTurma.setDocente(null);
            docenteTurma.setDiscente(null);
            docenteTurma.setPartExterno(null);
            docenteTurma.setPosDoc(null);
            docenteTurma.setEgresso(egresso);

        }

		for(DocenteTurma m : obj.getDocentesTurma()){
			if(m.getPessoa().getId() == docenteTurma.getPessoa().getId()){
				lista.addErro("Essa pessoa já foi associada a turma.");
			}
		}
		
		return lista;
	}
	
	public void validaRegimeLetivo(long idPrograma) throws NegocioException {
		ProgramaTipoRegimeLetivo pt = regimeLetivoDao.findAtualByPrograma(idPrograma);
		if(pt == null){
			throw new NegocioException("Para realizar o cadastro de turmas é necessário que o programa possua um regime letivo cadastrado. " +
							"Para realizar esta operação, utilizar a opção de dados cadastrais.");
		}
	}
	
	public void validaCadastro(Turma turma) throws NegocioException {
		if(ValidatorUtil.isEmpty(turma.getPrograma()) || ValidatorUtil.isEmpty(turma.getProgramaInstituicaoEnsino())) {
			throw new NegocioException("Não foi possível associar a turma ao programa. Entre em contato com o suporte do sistema.");
		}
		
		List<Disciplina> disciplinas = disciplinaDao.findDisciplinaByProgramaIes(null, turma.getPrograma().getId(), null, turma.getDisciplina().getId(), null, null);
		if( ValidatorUtil.isEmpty(disciplinas) ) {
			throw new NegocioException("Não foi encontrada esta disciplina no programa, por favor reinicie os procedimentos.");
		}
		
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(turmaDao.existeTurma(turma.getId(), turma.getNome(), turma.getAno(), turma.getRegimeLetivo().getId(), turma.getDisciplina().getId(), turma.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId())){
			lista.addErro("Já existe uma turma cadastrada para o mesmo ano, período, nome e disciplina informados.");
		}
		
		if(turma.getDisciplina().getCreditos() == 0){
			lista.addErro("Não é possível criar uma turma de uma disciplina que possui crédito igual a zero.");
		}
		
		if(turma.getCursos().isEmpty()){
			lista.addErro("A turma não possui curso(s) associado(s).");
		}
		
		if(ValidatorUtil.isEmpty(turma.getProgramaInstituicaoEnsino())){
			lista.addErro("A turma não possui programa e instituição de ensino.");
		}
		
		if(turma.getDocentesTurma().isEmpty()){
			
			lista.addErro("A turma não possui docentes associados.");
			
		}else{
			
			if(!turma.getCursos().isEmpty()){
				if(Long.valueOf(turma.getCargaHorariaDocentes()).doubleValue() != turma.getCursos().get(0).getCargaHoraria(turma.getDisciplina().getCreditos()))
					lista.addErro(	"O somatório da carga horária dos docentes é diferente da carga horária do curso.");
			}
			
			for(DocenteTurma dc : turma.getDocentesTurma()){
				if(dc.getCargaHoraria() == 0){
					lista.addErro(	"Não é possível cadastrar um docente com carga horária igual a zero em disciplinas que possuem crédito maior que zero.");
				}
				
				//Os programas poderão associar os egressos a qualquer tempo (Redmine #26500)
				if(!coletaHelper.isExistePessoaAno(dc.getIPessoaCategoriaMembro(), turma.getAno()) && dc.getEgresso() == null){
					lista.addErro(String.format("O %s %s não pertence ao programa no ano da turma %d.", dc.getDescricaoCategoria().toLowerCase(), dc.getPessoa().getNmPessoa(), turma.getAno()));
				}
			}
			
			int qtResponsaveis = 0;
			if ( turma.getDocentesTurma() != null && !turma.getDocentesTurma().isEmpty() ) {
				for ( DocenteTurma dt: turma.getDocentesTurma() ) {
					if ( dt.isInResponsavel() ) 
						qtResponsaveis++;
				}
			}

			if (qtResponsaveis == 0){
				lista.addErro("Não existe Docente Responsável pela Turma.");
			}else if (qtResponsaveis > 1){
				lista.addErro("Foi informado mais de um Docente Responsável pela Turma.");
			}
			
		}
		
		if(!lista.isEmpty()){
			throw new NegocioException(lista);
		}
	}

}
