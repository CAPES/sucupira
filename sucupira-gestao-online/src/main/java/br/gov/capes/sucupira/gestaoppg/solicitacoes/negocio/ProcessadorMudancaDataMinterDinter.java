package br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.sucupira.curso.dao.CursoConceitoDao;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoDataMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;

/**
 * Processador responsável pelas operações da solicitação do início de programa minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorMudancaDataMinterDinter extends ProcessadorSolicitacao<SolicitacaoCoordenador> {

	
	/** Responsável pelas consultas referentes ao coordenador */
	@Inject
	private PessoaDao pessoaDao;
	
	/** Indica se a solicitação é de alteração de início ou de fim de Programa Minter/Dinter */
	private boolean inicio;
	
	
	@Override
	public void solicitar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException, ArqException {
		
		for (SolicitacaoAlteracaoDataMinterDinter sol : solicitacao.getSolicitacaoAlteracaoMinterDinter()){
			inicio = sol.getDataInicioNova() != null;
			break;
		}
		
		validate(solicitacao, true);
		
		if (inicio)
			solicitacao.setTipo(getGenericDao().findByPrimaryKey(TipoSolicitacao.class, TipoSolicitacao.INICIO_MINTER_DINTER));
		else
			solicitacao.setTipo(getGenericDao().findByPrimaryKey(TipoSolicitacao.class, TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES));
		
		solicitacao.setNumero(processadorSequencial.gerarProximoNumeroSequencial(solicitacao.getTipo()));
		solicitacao.setAno(CalendarUtil.getAnoAtual());
		solicitacao.setDataSolicitacao(new Date());
		solicitacao.setObservacao(solicitacao.getDescricao());
		
		
		dao.save(solicitacao);
		anexarDocumentos(solicitacao);
		
		for(SolicitacaoAlteracaoDataMinterDinter s : solicitacao.getSolicitacaoAlteracaoMinterDinter()){
			s.setSolicitacao(solicitacao);
			dao.save(s);
		}
		
		if(solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			alterarStatus(solicitacao, StatusSolicitacao.ENVIADA);
		} else {
			alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		}
		
	}

	@Override
	public void reEnviar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException, ArqException {
		for (SolicitacaoAlteracaoDataMinterDinter sol : solicitacao.getSolicitacaoAlteracaoMinterDinter()){
			inicio = sol.getDataInicioNova() != null;
			break;
		}

		validate(solicitacao, false);
		
		solicitacao.setObservacao(solicitacao.getDescricao());
		
		dao.save(solicitacao);
		
		for(SolicitacaoAlteracaoDataMinterDinter s : solicitacao.getSolicitacaoAlteracaoMinterDinter()){
			s.setSolicitacao(solicitacao);
			dao.save(s);
		}
		
		anexarDocumentos(solicitacao);
		
		if(solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			alterarStatus(solicitacao, StatusSolicitacao.ENVIADA);
		} else {
			alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		}
	}
	
	public void removerSolicitacoes(List<SolicitacaoAlteracaoDataMinterDinter> removidas) throws DAOException{
		for (SolicitacaoAlteracaoDataMinterDinter s : removidas)
			remove(s);
	}

	@Override
	public void autorizar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException, ArqException {
		alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		notificarUsuario(solicitacao);
	}

	@Override
	public void retornar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException, ArqException {
		alterarStatus(solicitacao, StatusSolicitacao.RETORNADA);
		notificarUsuario(solicitacao);
	}

	@Override
	public void recusar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException, ArqException {
		alterarStatus(solicitacao, StatusSolicitacao.RECUSADA);
		notificarUsuario(solicitacao);
		
	}

	@Override
	public void homologar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException, ArqException, Exception {
		
		for (SolicitacaoAlteracaoDataMinterDinter s : solicitacao.getSolicitacaoAlteracaoMinterDinter()){
			
			ProgramaMinterDinter p = s.getMinterDinter();
			
			if (p.getNovaDataInicio() != null){
				String[] campos = {"dt_inicio", "dt_fim"};
				Object[] valores = {p.getNovaDataInicio(), p.getNovaDataFim()};
				getGenericDao().updateFields(ProgramaMinterDinter.class, p.getId(), campos, valores);
			} else {
				String[] campos = {"dt_fim"};
				Object[] valores = {p.getNovaDataFim()};
				getGenericDao().updateFields(ProgramaMinterDinter.class, p.getId(), campos, valores);
			}
			
		}
		
		alterarStatus(solicitacao, StatusSolicitacao.HOMOLOGADA);
		notificarUsuario(solicitacao);
	}

	@Override
	protected void notificarUsuario(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException, ArqException {
		String conteudo = 
				"Caro Solicitante,<br><br>" +
						"Sua solicitação de " + (solicitacao.getTipo().getId() == TipoSolicitacao.INICIO_MINTER_DINTER ? "início de programa minter e/ou dinter":"fim de programa minter e/ou dinter") + ", com os seguintes dados:<br><br>" +
						"Instituição de Ensino: <b>" + solicitacao.getIes().getNmPessoa() + "</b><br>" +
						"Programa: <b>" + solicitacao.getPrograma().getDescricao() + "</b><br>" +
						"Data da Solicitação: <b>" + StringUtil.formataData(solicitacao.getDataSolicitacao()) + "</b><br>" +
						"Justificativa: <b>" + solicitacao.getDescricao() + "</b><br><br>" +
						"foi analisada por <b>" + pessoaDao.findNomeByIdentificador(solicitacao.getUsuarioUltimaAlteracao()) + 
						"</b>, no dia <b>" + StringUtil.formataData(new Date()) + "</b>, na qual " +
						"apresenta a situação atual de <b>" + solicitacao.getStatus().getDescricao() + "</b>.";
		
		
		CorreioEletronico ce = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(solicitacao.getRelacionamento().getSubPapel().getPessoa().getId());
		String contato = ce.getDsCorreioEletronico();
		
		if(solicitacao.getTipo().getId() == TipoSolicitacao.INICIO_MINTER_DINTER)
			enviarEmail(contato, "Solicitação de Início de Programa Minter/Dinter", conteudo);
		else
			enviarEmail(contato, "Solicitação de Fim de Programa Minter/Dinter", conteudo);
	}
	
	/**
	 * Responsável por validar as regras de negócio que envolve a solicitação
	 * 
	 * @param solicitacao
	 * @param cadastro
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	private void validate(SolicitacaoCoordenador solicitacao, boolean cadastro) throws NegocioException, DAOException{
		if(ValidatorUtil.isEmpty(solicitacao.getSolicitacaoAlteracaoMinterDinter()))
			throw new NegocioException("É necessário informar no mínimo um programa minter e/ou dinter para a solicitação.");
        List<Long> idsMinterDinter = new ArrayList<Long>();

        if (ValidatorUtil.isNotEmpty(solicitacao.getSolicitacaoAlteracaoMinterDinter())) {
            Map<String, Date> projetoDtInicioMinter = new HashMap<>();
            Map<String, Date> projetoDtInicioDinter = new HashMap<>();

			for (SolicitacaoAlteracaoDataMinterDinter s : solicitacao.getSolicitacaoAlteracaoMinterDinter()) {
				idsMinterDinter.add(s.getMinterDinter().getId());

				if (inicio) {
					if (s.getMinterDinter().getTipoPrograma() != null) {
						if (obterTiposIguaisMinter().contains((int) s.getMinterDinter().getTipoPrograma().getId()))
							projetoDtInicioMinter.put(s.getMinterDinter().getCodigoProposta(), s.getDataInicioNova());
						else if (obterTiposIguaisDinter().contains((int) s.getMinterDinter().getTipoPrograma().getId()))
							projetoDtInicioDinter.put(s.getMinterDinter().getCodigoProposta(), s.getDataInicioNova());
					}
				}
			}

            if (inicio) {
                List<CursoConceito> conceitos = getDao(CursoConceitoDao.class).findByPrograma(solicitacao.getPrograma().getId());
                if (!projetoDtInicioMinter.isEmpty())
                    validaProjetosSolicitacoes(solicitacao.getPrograma().getId(), obterTiposIguaisMinter(), conceitos, projetoDtInicioMinter,  true, cadastro);
                if (!projetoDtInicioDinter.isEmpty())
                    validaProjetosSolicitacoes(solicitacao.getPrograma().getId(), obterTiposIguaisDinter(), conceitos, projetoDtInicioDinter, false, cadastro);
            }

            if (cadastro && solicitacaoDataMinterDinterDao.existeSolicitacaoDataMinterDinter(idsMinterDinter, inicio)) {
                if (inicio)
                    throw new NegocioException("Um ou mais programas selecionados já possuem uma solicitação de data de início em andamento");
                else
                    throw new NegocioException("Um ou mais programas selecionados já possuem uma solicitação de data de fim em andamento");
            }
        }
    }

    private void validaProjetosSolicitacoes(Long idPrograma, List<Integer> tiposIguais, List<CursoConceito> conceitos, Map<String, Date> datasInicio, Boolean isMestrado, Boolean isCadastro ) throws NegocioException {

		CursoConceito conceito = new CursoConceito();
		conceito = getCursoConceito(conceitos, isMestrado, conceito);
		int qtdePropostasPrograma = solicitacaoDataMinterDinterDao.qtdProgramasMinterDinterAtivoByTiposPrograma(idPrograma, tiposIguais);
		int qtdeSolicitacoesAndamento = solicitacaoDataMinterDinterDao.qtdeSolicitacaoDataMinterDinterInicio(idPrograma, tiposIguais,  (!isCadastro ? datasInicio.keySet() : null));
		int limiteSolicitacoes = 0;

		if (conceito.getNrConceito() >= 4 && conceito.getNrConceito() <= 7)
			limiteSolicitacoes = (conceito.getNrConceito() <= 5) ? 1 : 2;

		boolean limiteSolicitacoesProjetosExcedido = (qtdeSolicitacoesAndamento + qtdePropostasPrograma) >= limiteSolicitacoes;

        if (limiteSolicitacoesProjetosExcedido) {
            if (conceito.getNrConceito() >= 6)
                throw new NegocioException("Data de Início de Funcionamento: Só poderá ser solicitado início após término de um dos dois projeto do mesmo tipo");
            else
                throw new NegocioException("Data de Início de Funcionamento: Só poderá ser solicitado início após término do projeto do mesmo tipo.");
        }

		//Validação das datas de inicio
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		Date dataFinalUltimoProjetoEncerrado = solicitacaoDataMinterDinterDao.findDataFimUltimoProjetoConcluido(idPrograma, tiposIguais);

		for (Map.Entry<String, Date> mapa : datasInicio.entrySet()) {
			String cdProjeto = mapa.getKey();
			Date dataInicioNova = mapa.getValue();
			Date dataRecomendacaoCurso = getDao(ProgramaMinterDinterDao.class).findDataRecomendacaoProjeto(cdProjeto);

			if (dataRecomendacaoCurso != null && removerHoras(dataInicioNova).before(removerHoras(dataRecomendacaoCurso)))
				throw new NegocioException("Data de Início de Funcionamento: A data de início de funcionamento não pode ser anterior à data de recomendação do projeto.");

			if (dataInicioNova != null && dataFinalUltimoProjetoEncerrado != null &&
					(removerHoras(dataFinalUltimoProjetoEncerrado).equals(removerHoras(dataInicioNova)) ||
							removerHoras(dataInicioNova).before(removerHoras(dataFinalUltimoProjetoEncerrado))))
				throw new NegocioException("Data de Início de Funcionamento: Informe uma data posterior a " + sdf.format(dataFinalUltimoProjetoEncerrado));
		}
    }

	private static CursoConceito getCursoConceito(List<CursoConceito> conceitos, Boolean isMestrado, CursoConceito conceito) {
		for (CursoConceito c : conceitos) {
            if (isMestrado && c.getCurso() != null && c.getCurso().getGrauAcademico() != null && c.getCurso().getGrauAcademico().isMestradoAcademicoOrProfissional()) {
                conceito = c;
                break;
            } else if (!isMestrado && c.getCurso() != null && c.getCurso().getGrauAcademico() != null && c.getCurso().getGrauAcademico().isDoutoradoAcademicoOrProfissional()) {
                conceito = c;
                break;
            }
        }
		return conceito;
	}

	private static Date removerHoras(Date data) {
        if (data == null) return null;
        long time = data.getTime();
        long timeWithoutTime = time - (time % (24 * 60 * 60 * 1000));
        return new Date(timeWithoutTime);
    }

    private List<Integer> obterTiposIguaisMinter() {
        List<Integer> tiposMinter = new ArrayList<Integer>();
        tiposMinter.add(TipoMinterDinter.MINTER);
        tiposMinter.add(TipoMinterDinter.MINTER_INTERNACIONAL);
        tiposMinter.add(TipoMinterDinter.PCI_MINTER);
        tiposMinter.add(TipoMinterDinter.PCI_MINTER_INTERNACIONAL);
        tiposMinter.add(TipoMinterDinter.PCI_MESTRADO);
        tiposMinter.add(TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL);
        tiposMinter.add(TipoMinterDinter.TURMA_FORA_SEDE_MESTRADO);
        tiposMinter.add(TipoMinterDinter.TURMA_FORA_SEDE_INTERNACIONAL_MESTRADO);
        tiposMinter.add(TipoMinterDinter.MINTER_DINTER);
        return tiposMinter;
    }

    private List<Integer> obterTiposIguaisDinter() {
        List<Integer> tiposDinter = new ArrayList<Integer>();
        tiposDinter.add(TipoMinterDinter.DINTER);
        tiposDinter.add(TipoMinterDinter.DINTER_INTERNACIONAL);
        tiposDinter.add(TipoMinterDinter.PCI_DINTER);
        tiposDinter.add(TipoMinterDinter.PCI_DINTER_INTERNACIONAL);
        tiposDinter.add(TipoMinterDinter.PCI_DOUTORADO);
        tiposDinter.add(TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL);
        tiposDinter.add(TipoMinterDinter.TURMA_FORA_SEDE_DOUTORADO);
        tiposDinter.add(TipoMinterDinter.TURMA_FORA_SEDE_INTERNACIONAL_DOUTORADO);
        tiposDinter.add(TipoMinterDinter.MINTER_DINTER);
        return tiposDinter;
    }

}
