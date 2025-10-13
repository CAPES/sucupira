package br.gov.capes.sucupira.coletaonline;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.*;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dominio.*;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorEgresso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.Mockito.when;

public class EgressoTest extends AbstractSucupiraTeste {
    @InjectMocks
    ProcessadorEgresso processadorEgresso;
    @Mock
    EgressoDao egressoDao;
    @Mock
    ServicoPessoa servicoPessoa;
    @Mock
    private RelacionamentoPessoaDao relacionamentoPessoaDao;
    @Mock
    private PapelPessoaDao papelDao;
    @Mock
    GenericDao genericDao;

    @Override
    public void inicializaProcessador() {

    }

    @Override
    public void inicializaDao() {

    }

    private Egresso getEgresso() {
        Egresso e = new Egresso();
        e.setIdAddEgresso(1);
        e.setId(2);
        e.setRelacionamentoPessoa(new RelacionamentoPessoa(1));
        e.getRelacionamentoPessoa().setSubPapel(new PapelPessoa(1));
        e.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica(1));
        e.getRelacionamentoPessoa().setSuperPapel(new PapelPessoa(2));
        e.setAno(2000);
        e.setDiscente(new Discente(1));
        e.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(1));
        e.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(1));
        e.getProgramaInstituicaoEnsino().setPrograma(new Programa(1));
        e.setPrograma(new Programa(1));
        return e;
    }


    private Discente getDiscente() {
        Discente discente = new Discente(1);
        discente.setAssociacaoIesDiscenteAtual(new DiscenteIes());
        discente.setPessoa(new PessoaFisica(1));
        discente.getAssociacaoIesDiscenteAtual().setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(1));
        discente.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(1));
        discente.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino().setPrograma(new Programa(1));
        discente.setPrograma(new Programa(1));
        return discente;
    }




    @Test
    public void testeCadastro() throws DAOException {

        Date date = new Date();
        Egresso egressoBanco = new Egresso();
        egressoBanco.setId(1);
        Discente discente = getDiscente();

        PapelPessoa ppEgresso = new PapelPessoa(1);
        ppEgresso.setTipoPapel(new TipoPapelPessoa(TipoPapelPessoa.TIPO_PAPEL_EGRESSO));

        PapelPessoa ppIES = new PapelPessoa(1);
        ppIES.setTipoPapel(new TipoPapelPessoa(TipoPapelPessoa.TIPO_PAPEL_IES));


        when(egressoDao.findEgressoByDiscente(discente.getId())).thenReturn(null);
        when(papelDao.findProjetadoByPessoaTipoPapel(discente.getPessoa().getId(), TipoPapelPessoa.TIPO_PAPEL_EGRESSO)).thenReturn(ppEgresso);
        when(papelDao.findProjetadoByPessoaTipoPapel(discente.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId(), TipoPapelPessoa.TIPO_PAPEL_IES)).thenReturn(ppIES);

        RelacionamentoPessoa rel = getRelacionamentoPessoa();

        when(
                relacionamentoPessoaDao.findRelacionamentoPessoaBySubPapelSuperPapel(discente.getPessoa().getId(),  TipoPapelPessoa.TIPO_PAPEL_EGRESSO,
                        discente.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId(), TipoPapelPessoa.TIPO_PAPEL_IES,TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO)
        ).thenReturn(rel);


        Mockito.doAnswer(new Answer<Egresso>() {
            @Override
            public Egresso answer(InvocationOnMock invocation) throws Throwable {
                Double id = new Double((Math.random() + 1 ) * 10);
                Egresso egresso = ((Egresso) invocation.getArguments()[0]);
                egresso.setId(id.longValue());
                return egresso;
            }
        }).when(genericDao).save(new Egresso());

        TrabalhoConclusao t = new TrabalhoConclusao();
        t.setProducao(new Producao());
        t.getProducao().setDataProducao(new Date());

        Egresso egressoSalvo = processadorEgresso.cadastrarEgresso(discente,t);

        validaEgresso(egressoSalvo, discente );

    }

    private RelacionamentoPessoa getRelacionamentoPessoa() {
        RelacionamentoPessoa rel = new RelacionamentoPessoa();
        rel.setId(1);
        rel.setTipoRelacionamento(new TipoRelacionamentoPessoa(TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO));
        rel.setSubPapel(new PapelPessoa());
        rel.getSubPapel().setTipoPapel(new TipoPapelPessoa(TipoPapelPessoa.TIPO_PAPEL_EGRESSO));
        rel.setSuperPapel(new PapelPessoa());
        rel.getSuperPapel().setTipoPapel(new TipoPapelPessoa(TipoPapelPessoa.TIPO_PAPEL_IES));
        return rel;
    }

    private void validaEgresso(Egresso egressoSalvo, Discente discente) {
        assertNotEquals(0,egressoSalvo.getId());
        assertNotEquals(0,egressoSalvo.getDiscente().getId());
        assertNotEquals(0,egressoSalvo.getProgramaInstituicaoEnsino().getId());
        assertNotEquals(0,egressoSalvo.getRelacionamentoPessoa().getId());
        assertNotEquals(0,egressoSalvo.getPrograma().getId());
        assertNotEquals(0,egressoSalvo.getAno());
        assertEquals(discente.getId(), egressoSalvo.getDiscente().getId());
        assertEquals(discente.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino().getId(), egressoSalvo.getProgramaInstituicaoEnsino().getId());
        assertEquals(discente.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino().getPrograma().getId(), egressoSalvo.getPrograma().getId());
        assertEquals(TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO, egressoSalvo.getRelacionamentoPessoa().getTipoRelacionamento().getId());
        assertEquals(TipoPapelPessoa.TIPO_PAPEL_EGRESSO, egressoSalvo.getRelacionamentoPessoa().getSubPapel().getTipoPapel().getId());
        assertEquals(TipoPapelPessoa.TIPO_PAPEL_IES, egressoSalvo.getRelacionamentoPessoa().getSuperPapel().getTipoPapel().getId());
    }
}
