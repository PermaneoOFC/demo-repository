import { useCallback, useEffect, useState } from 'react';
import { Plus, RefreshCcw } from 'lucide-react';
import Modal from '../../../components/ui/Modal.jsx';
import { allSchoolRows, schoolApiAvailable, schoolRequest } from '../../../services/schoolApi.js';
import styles from './SchoolManagement.module.css';

const today = () => new Intl.DateTimeFormat('sv-SE', { timeZone: 'America/Sao_Paulo' }).format(new Date());
const MANAGEMENT = ['ADMINISTRADOR', 'DIRETOR', 'COORDENADOR'];
const blankStudent = { nome: '', numeroMatricula: '', dataNascimento: '', email: '', telefone: '', idTurma: '', dataIngresso: today(), nomeResponsavel: '', contatoResponsavel: '', idUsuario: '' };
const blankClass = { nomeTurma: '', serie: '', anoLetivo: new Date().getFullYear(), turno: '', idProfessorResponsavel: '', capacidadeMaxima: '', sala: '', ativa: true };
const field = (label, name, type = 'text', required = false, extras = {}) => ({ label, name, type, required, ...extras });
const studentFields = [field('Nome completo', 'nome', 'text', true, { maxLength: 150 }), field('Número de matrícula', 'numeroMatricula', 'text', true, { maxLength: 100 }), field('Data de nascimento', 'dataNascimento', 'date'), field('E-mail', 'email', 'email', false, { maxLength: 150 }), field('Telefone', 'telefone', 'tel', false, { maxLength: 20 }), field('Data de ingresso', 'dataIngresso', 'date', true), field('Nome do responsável', 'nomeResponsavel', 'text', true, { maxLength: 150 }), field('Contato do responsável', 'contatoResponsavel', 'tel', true, { maxLength: 20 }), field('ID da conta estudantil existente', 'idUsuario', 'number', false, { min: 1 })];
const classFields = [field('Nome da turma', 'nomeTurma', 'text', true, { maxLength: 100 }), field('Série/ano escolar', 'serie', 'text', true, { maxLength: 50 }), field('Ano letivo', 'anoLetivo', 'number', true, { min: 1901, max: 2155 }), field('Professor responsável (ID)', 'idProfessorResponsavel', 'number', false, { min: 1 }), field('Capacidade máxima', 'capacidadeMaxima', 'number', false, { min: 1, max: 1000 }), field('Sala', 'sala', 'text', false, { maxLength: 50 })];

export default function SchoolManagement({ initialAction, onClose, onDataChange }) {
  const [token, setToken] = useState('');
  const [credential, setCredential] = useState({ emailUsuario: '', senha: '', idInstituicao: '' });
  const [classes, setClasses] = useState([]);
  const [students, setStudents] = useState([]);
  const [enrollments, setEnrollments] = useState([]);
  const [teachers, setTeachers] = useState([]);
  const [action, setAction] = useState(initialAction);
  const [selected, setSelected] = useState(null);
  const [values, setValues] = useState(blankStudent);
  const [photo, setPhoto] = useState(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const request = useCallback((path, options) => schoolRequest(path, { token, ...options }), [token]);
  const reload = useCallback(async () => {
    const [nextClasses, nextStudents, nextEnrollments, nextTeachers] = await Promise.all([
      allSchoolRows('/turmas', token), allSchoolRows('/alunos', token), allSchoolRows('/matriculas', token), allSchoolRows('/professores', token),
    ]);
    setClasses(nextClasses); setStudents(nextStudents); setEnrollments(nextEnrollments); setTeachers(nextTeachers);
    onDataChange?.({ classes: nextClasses, students: nextStudents, enrollments: nextEnrollments });
  }, [token, onDataChange]);
  useEffect(() => { if (token) reload().catch((cause) => setError(cause.message)); }, [token, reload]);
  const activeClasses = classes.filter((item) => item.ativa);
  const activeEnrollments = enrollments.filter((item) => item.statusMatricula === 'ATIVA');
  const activeStudents = students.filter((item) => item.ativo && activeEnrollments.some((enrollment) => enrollment.idAluno === item.idAluno));
  const schoolClass = (id) => classes.find((item) => item.idTurma === id);
  const enrollmentFor = (id) => activeEnrollments.find((item) => item.idAluno === id);
  const change = (name, value) => setValues((current) => ({ ...current, [name]: value }));
  const start = (type, item = null) => {
    setError(''); setMessage(''); setPhoto(null); setSelected(item);
    if (type === 'student') setValues(item ? {
      nome: item.nome, numeroMatricula: item.codigoExterno || '', dataNascimento: item.dataNascimento || '', email: item.email || '', telefone: item.telefone || '',
      idTurma: enrollmentFor(item.idAluno)?.idTurma || '', dataIngresso: enrollmentFor(item.idAluno)?.dataMatricula || today(), idUsuario: item.idUsuario || '',
      nomeResponsavel: '', contatoResponsavel: '',
    } : blankStudent);
    if (type === 'class') setValues(item ? { ...item, idProfessorResponsavel: item.idProfessorResponsavel || '', capacidadeMaxima: item.capacidadeMaxima || '' } : blankClass);
    if (type === 'transfer') setValues({ idTurma: '' });
    setAction(type);
  };
  const perform = async (task, success) => {
    setBusy(true); setError(''); setMessage('');
    try { await task(); await reload(); setAction(''); setSelected(null); setMessage(success); }
    catch (cause) { await reload().catch(() => {}); setError(cause.message); }
    finally { setBusy(false); }
  };
  const login = async (event) => {
    event.preventDefault(); setBusy(true); setError('');
    try {
      const result = await schoolRequest('/auth/login', { method: 'POST', body: { ...credential, idInstituicao: Number(credential.idInstituicao) } });
      if (!MANAGEMENT.includes(result.nomePerfil)) throw new Error('Esta área exige perfil de direção ou coordenação.');
      setCredential((previous) => ({ ...previous, senha: '' })); setToken(result.token); setMessage(`Acesso institucional: ${result.nomeUsuario}`);
    } catch (cause) { setError(cause.message); }
    finally { setBusy(false); }
  };
  const submit = (event) => {
    event.preventDefault();
    if (action === 'class') return perform(() => request(selected ? `/turmas/${selected.idTurma}` : '/turmas', {
      method: selected ? 'PUT' : 'POST', body: { ...values, anoLetivo: Number(values.anoLetivo), capacidadeMaxima: values.capacidadeMaxima ? Number(values.capacidadeMaxima) : null, idProfessorResponsavel: values.idProfessorResponsavel ? Number(values.idProfessorResponsavel) : null },
    }), selected ? 'Turma atualizada.' : 'Turma cadastrada.');
    if (action === 'transfer') return perform(() => request(`/matriculas/${enrollmentFor(selected.idAluno)?.idMatricula}/transferencias`, {
      method: 'POST', body: { idTurma: Number(values.idTurma) },
    }), 'Transferência registrada com histórico preservado.');
    if (action === 'student') return perform(async () => {
      if (selected) {
        await request(`/alunos/${selected.idAluno}`, { method: 'PUT', body: {
          idUsuario: values.idUsuario ? Number(values.idUsuario) : null, codigoExterno: values.numeroMatricula.trim(), nome: values.nome.trim(), dataNascimento: values.dataNascimento || null, email: values.email || null, telefone: values.telefone || null, ativo: selected.ativo,
        } });
      } else {
        if (students.some((item) => item.codigoExterno?.trim().toLowerCase() === values.numeroMatricula.trim().toLowerCase())) throw new Error('Número de matrícula já cadastrado nesta instituição.');
        const enrolled = await request('/cadastros/alunos', { method: 'POST', body: {
          ...values, numeroMatricula: values.numeroMatricula.trim(), nome: values.nome.trim(), idTurma: Number(values.idTurma), dataNascimento: values.dataNascimento || null, email: values.email || null,
          idUsuario: values.idUsuario ? Number(values.idUsuario) : null,
        } });
        if (photo) { const form = new FormData(); form.append('foto', photo); await request(`/alunos/${enrolled.idAluno}/foto`, { method: 'PUT', body: form }); }
      }
    }, selected ? 'Dados do estudante atualizados.' : 'Estudante matriculado com sucesso.');
  };
  const input = (item) => <label key={item.name}>{item.label}<input type={item.type} required={item.required} maxLength={item.maxLength} min={item.min} max={item.max} value={values[item.name] ?? ''} onChange={(event) => change(item.name, event.target.value)} /></label>;
  return <section className={styles.management} aria-label="Gestão escolar institucional">
    <div className={styles.header}><h2>Gestão de alunos e turmas</h2><div className={styles.actions}><button type="button" onClick={onClose}>Voltar ao acompanhamento</button>{token && <button type="button" onClick={() => { setToken(''); setStudents([]); setClasses([]); setEnrollments([]); setAction(''); }}>Sair</button>}</div></div>
    {!schoolApiAvailable && <p role="alert" className={styles.message}>Cadastro institucional indisponível: a API segura ainda não foi configurada neste ambiente. Não informe dados reais na demonstração.</p>}
    {schoolApiAvailable && !token && <form className={styles.form} onSubmit={login}><p className={styles.intro}>Entre com sua conta institucional. Os dados serão enviados apenas à API da instituição.</p><div className={styles.fields}>
      <label>E-mail institucional<input type="email" autoComplete="username" required value={credential.emailUsuario} onChange={(event) => setCredential({ ...credential, emailUsuario: event.target.value })} /></label>
      <label>Senha<input type="password" autoComplete="current-password" required value={credential.senha} onChange={(event) => setCredential({ ...credential, senha: event.target.value })} /></label>
      <label>ID da instituição<input type="number" min="1" required value={credential.idInstituicao} onChange={(event) => setCredential({ ...credential, idInstituicao: event.target.value })} /></label>
    </div><div className={styles.footer}><button className={styles.primary} disabled={busy}>{busy ? 'Entrando…' : 'Entrar'}</button></div></form>}
    {token && <><p className={styles.intro}>Registros institucionais. Novos alunos começam sem frequência e notas.</p><div className={styles.summary}><span>{activeStudents.length} alunos ativos</span><span>{activeClasses.length} turmas ativas</span></div>
      <div className={styles.actions}><button type="button" className={styles.primary} onClick={() => start('student')}><Plus size={16} /> Adicionar aluno</button><button type="button" className={styles.primary} onClick={() => start('class')}><Plus size={16} /> Adicionar turma</button><button type="button" onClick={() => reload().catch((cause) => setError(cause.message))}><RefreshCcw size={16} /> Atualizar</button></div>
      <div className={styles.list}><h3>Turmas</h3>{classes.length === 0 && <p className={styles.message}>Nenhuma turma cadastrada. Comece adicionando uma turma.</p>}{classes.map((item) => <div className={styles.row} key={item.idTurma}><div><b>{item.nomeTurma}</b><small>{item.serie} · {item.anoLetivo} · {item.turno || 'Turno não informado'} · {activeEnrollments.filter((enrollment) => enrollment.idTurma === item.idTurma).length} alunos · {item.ativa ? 'Ativa' : 'Arquivada'}</small></div><div className={styles.rowActions}><button type="button" onClick={() => start('class', item)}>Editar</button>{item.ativa && <button type="button" disabled={busy} onClick={() => perform(() => request(`/turmas/${item.idTurma}`, { method: 'DELETE' }), 'Turma arquivada.')}>Arquivar</button>}</div></div>)}</div>
      <div className={styles.list}><h3>Alunos</h3>{students.length === 0 && <p className={styles.message}>Nenhum estudante cadastrado nesta instituição.</p>}{students.map((item) => <div className={styles.row} key={item.idAluno}><div><b>{item.nome}</b><small>{item.codigoExterno || 'Sem matrícula'} · {schoolClass(enrollmentFor(item.idAluno)?.idTurma)?.nomeTurma || 'Sem turma ativa'} · {item.ativo ? 'Ativo' : 'Inativo'}</small></div><div className={styles.rowActions}><button type="button" onClick={() => start('student', item)}>Editar</button>{enrollmentFor(item.idAluno) && <><button type="button" onClick={() => start('transfer', item)}>Transferir</button><button type="button" disabled={busy} onClick={() => perform(() => request(`/matriculas/${enrollmentFor(item.idAluno).idMatricula}/inativar`, { method: 'PATCH' }), 'Matrícula inativada sem excluir o histórico.')}>Inativar</button></>}</div></div>)}</div>
    </>}
    {message && <p role="status" className={styles.message}>{message}</p>}{error && <p role="alert" className={styles.error}>{error}</p>}
    {token && action && <Modal labelledBy="school-dialog-title" onClose={() => { if (!busy) setAction(''); }}><form className={styles.form} onSubmit={submit}><h2 id="school-dialog-title">{action === 'class' ? selected ? 'Editar turma' : 'Adicionar turma' : action === 'transfer' ? 'Transferir aluno' : selected ? 'Editar aluno' : 'Adicionar aluno'}</h2>
      <div className={styles.fields}>{action === 'class' ? <>{classFields.map((item) => item.name === 'idProfessorResponsavel' ? <label key={item.name}>Professor responsável<select value={values.idProfessorResponsavel || ''} onChange={(event) => change('idProfessorResponsavel', event.target.value)}><option value="">Não atribuído</option>{teachers.filter((person) => person.ativo).map((person) => <option key={person.idProfessor} value={person.idProfessor}>{person.nome}</option>)}</select></label> : input(item))}<label>Turno<select required value={values.turno || ''} onChange={(event) => change('turno', event.target.value)}><option value="">Selecione</option>{['Manhã', 'Tarde', 'Noite', 'Integral'].map((name) => <option key={name}>{name}</option>)}</select></label><label>Situação<select value={values.ativa ? 'true' : 'false'} onChange={(event) => change('ativa', event.target.value === 'true')}><option value="true">Ativa</option><option value="false">Arquivada</option></select></label></> : action === 'transfer' ? <label>Nova turma<select required value={values.idTurma} onChange={(event) => change('idTurma', event.target.value)}><option value="">Selecione</option>{activeClasses.filter((item) => item.idTurma !== enrollmentFor(selected.idAluno)?.idTurma).map((item) => <option key={item.idTurma} value={item.idTurma}>{item.nomeTurma} · {item.anoLetivo}</option>)}</select></label> : <>{studentFields.filter((item) => !selected || !['nomeResponsavel', 'contatoResponsavel', 'dataIngresso'].includes(item.name)).map(input)}{!selected && <label>Turma<select required value={values.idTurma} onChange={(event) => change('idTurma', event.target.value)}><option value="">Selecione uma turma</option>{activeClasses.map((item) => <option key={item.idTurma} value={item.idTurma}>{item.nomeTurma} · {item.serie} · {item.turno}</option>)}</select></label>}{!selected && <label>Foto opcional (até 1 MB)<input type="file" accept="image/jpeg,image/png,image/webp" onChange={(event) => { const file = event.target.files[0]; if (file && file.size > 1024 * 1024) { setError('A foto deve ter até 1 MB.'); setPhoto(null); } else { setError(''); setPhoto(file || null); } }} /></label>}</>}</div>
      {action === 'student' && selected && <p className={styles.message}>Para vincular uma conta do estudante, use a gestão institucional de usuários. A edição preserva a matrícula e o histórico.</p>}
      {error && <p role="alert" className={styles.error}>{error}</p>}<div className={styles.footer}><button type="button" disabled={busy} onClick={() => { setAction(''); setError(''); }}>Cancelar</button><button className={styles.primary} type="submit" disabled={busy || (action === 'student' && !selected && activeClasses.length === 0)}>{busy ? 'Salvando…' : 'Salvar'}</button></div></form></Modal>}
  </section>;
}
