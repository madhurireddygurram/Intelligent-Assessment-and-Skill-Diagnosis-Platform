
import { useCallback, useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import {
  AlertCircle,
  BookOpenCheck,
  CheckCircle2,
  Info,
  ListChecks,
  Plus,
} from 'lucide-react';
import { AdminLayout } from '../../components/common/AdminLayout';
import { EmptyState, ErrorBanner, LoadingSpinner } from '../../components/common/Feedback';
import { examService } from '../../services/examService';
import { extractApiError } from '../../services/apiClient';
import './AdminPortal.css';

export function AdminQuestionsPage() {
  const { examId: routeExamId } = useParams();
  const navigate = useNavigate();

  const [exams, setExams] = useState([]);
  const [selectedExamId, setSelectedExamId] = useState(routeExamId ? String(routeExamId) : '');
  const [questions, setQuestions] = useState([]);

  const [loadingExams, setLoadingExams] = useState(true);
  const [loadingQuestions, setLoadingQuestions] = useState(false);
  const [error, setError] = useState('');

  // Add question form
  const [questionText, setQuestionText] = useState('');
  const [topic, setTopic] = useState('');
  const [difficulty, setDifficulty] = useState('MEDIUM');
  const [optionA, setOptionA] = useState('');
  const [optionB, setOptionB] = useState('');
  const [optionC, setOptionC] = useState('');
  const [optionD, setOptionD] = useState('');
  const [correctOption, setCorrectOption] = useState('A');
  const [marks, setMarks] = useState('2');
  const [fieldErrors, setFieldErrors] = useState({});
  const [submitError, setSubmitError] = useState('');
  const [submitSuccess, setSubmitSuccess] = useState('');
  const [saving, setSaving] = useState(false);

  const loadExams = useCallback(async () => {
    setLoadingExams(true);
    setError('');

    try {
      const list = await examService.getAllExams();
      const safeList = Array.isArray(list) ? list : [];

      setExams(safeList);

      if (routeExamId) {
        setSelectedExamId(String(routeExamId));
      } else if (safeList.length > 0) {
        setSelectedExamId((prev) => prev || String(safeList[0].examId));
      }
    } catch (err) {
      setError(extractApiError(err, 'Failed to load examinations.'));
    } finally {
      setLoadingExams(false);
    }
  }, [routeExamId]);

  const loadQuestions = useCallback(async (targetExamId) => {
    if (!targetExamId) {
      setQuestions([]);
      return;
    }

    setLoadingQuestions(true);
    setError('');

    try {
      const list = await examService.getQuestionsByExamId(targetExamId);
      setQuestions(Array.isArray(list) ? list : []);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load questions for the selected exam.'));
    } finally {
      setLoadingQuestions(false);
    }
  }, []);

  useEffect(() => {
    loadExams();
  }, [loadExams]);

  useEffect(() => {
    if (selectedExamId) {
      loadQuestions(selectedExamId);
    }
  }, [selectedExamId, loadQuestions]);

  const selectedExam = useMemo(
    () => exams.find((ex) => String(ex.examId) === String(selectedExamId)) || null,
    [exams, selectedExamId]
  );

  const totalAssignedMarks = useMemo(
    () => questions.reduce((sum, q) => sum + (Number(q.marks) || 0), 0),
    [questions]
  );

  const handleExamChange = (nextId) => {
    setSelectedExamId(nextId);
    setSubmitSuccess('');
    setSubmitError('');

    if (routeExamId && nextId) {
      navigate(`/admin/exams/${nextId}/questions`, { replace: true });
    }
  };

  const validateQuestion = () => {
    const errors = {};

    if (!selectedExamId) errors.examId = 'Select an examination.';
    if (!questionText.trim()) errors.questionText = 'Question text is required.';

    if (!topic.trim()) {
      errors.topic = 'Question topic is required.';
    } else if (topic.trim().length > 100) {
      errors.topic = 'Topic cannot exceed 100 characters.';
    }

    if (!['EASY', 'MEDIUM', 'HARD'].includes(difficulty)) {
      errors.difficulty = 'Select a valid difficulty.';
    }

    if (!optionA.trim()) errors.optionA = 'Option A is required.';
    if (!optionB.trim()) errors.optionB = 'Option B is required.';
    if (!optionC.trim()) errors.optionC = 'Option C is required.';
    if (!optionD.trim()) errors.optionD = 'Option D is required.';

    if (!['A', 'B', 'C', 'D'].includes(correctOption)) {
      errors.correctOption = 'Select A, B, C, or D.';
    }

    const marksNum = Number(marks);

    if (!Number.isInteger(marksNum) || marksNum < 1) {
      errors.marks = 'Marks must be a whole number of at least 1.';
    }

    setFieldErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleAddQuestion = async (e) => {
    e.preventDefault();
    setSubmitError('');
    setSubmitSuccess('');

    if (!validateQuestion()) return;

    setSaving(true);

    try {
      const responseMsg = await examService.addQuestion({
        examId: Number(selectedExamId),
        questionText: questionText.trim(),
        topic: topic.trim(),
        optionA: optionA.trim(),
        optionB: optionB.trim(),
        optionC: optionC.trim(),
        optionD: optionD.trim(),
        correctOption,
        marks: Number(marks),
        difficulty,
      });

      setSubmitSuccess(
        typeof responseMsg === 'string' && responseMsg.trim()
          ? responseMsg
          : 'Question added successfully.'
      );

      setQuestionText('');
      setTopic('');
      setDifficulty('MEDIUM');
      setOptionA('');
      setOptionB('');
      setOptionC('');
      setOptionD('');
      setCorrectOption('A');
      setMarks('2');
      setFieldErrors({});

      await loadQuestions(selectedExamId);
    } catch (err) {
      setSubmitError(extractApiError(err, 'Failed to add question.'));
    } finally {
      setSaving(false);
    }
  };

  return (
    <AdminLayout
      title="Question Bank"
      subtitle="Inspect existing MCQ questions and add new questions per examination"
    >
      <ErrorBanner message={error} onRetry={() => loadQuestions(selectedExamId)} />

      {loadingExams ? (
        <LoadingSpinner label="Loading examinations..." fullHeight />
      ) : exams.length === 0 ? (
        <EmptyState
          icon={BookOpenCheck}
          title="No Examinations Found"
          description="Create an examination first before adding MCQ questions."
          action={
            <Link to="/admin/exams" className="btn btn-teal">
              Go to Manage Examinations
            </Link>
          }
        />
      ) : (
        <>
          {/* Exam Selector Bar */}
          <div
            className="card card-padded"
            style={{
              marginBottom: '22px',
              display: 'flex',
              flexWrap: 'wrap',
              alignItems: 'center',
              justifyContent: 'space-between',
              gap: '16px',
            }}
          >
            <div
              style={{
                display: 'flex',
                alignItems: 'center',
                gap: '12px',
                flexWrap: 'wrap',
                flex: 1,
              }}
            >
              <label htmlFor="select-exam-questions" className="form-label" style={{ margin: 0 }}>
                Selected Examination:
              </label>

              <select
                id="select-exam-questions"
                className="form-control"
                style={{ maxWidth: '380px' }}
                value={selectedExamId}
                onChange={(e) => handleExamChange(e.target.value)}
              >
                {exams.map((ex) => (
                  <option key={ex.examId} value={String(ex.examId)}>
                    #{ex.examId} — {ex.examName} ({ex.totalMarks} marks)
                  </option>
                ))}
              </select>
            </div>

            {selectedExam ? (
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: '10px' }}>
                <span className="badge badge-primary">
                  {questions.length} Questions
                </span>

                <span className="badge badge-neutral">
                  Question Marks Sum: {totalAssignedMarks} / {selectedExam.totalMarks}
                </span>
              </div>
            ) : null}
          </div>

          <div className="admin-two-col">
            {/* Questions List */}
            <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
              <div className="alert alert-info">
                <Info size={17} style={{ flexShrink: 0, marginTop: '2px' }} />
                <span>
                  For assessment security, correct answer keys are hidden in the question bank
                  overview.
                </span>
              </div>

              {loadingQuestions ? (
                <LoadingSpinner label="Loading questions..." />
              ) : questions.length === 0 ? (
                <EmptyState
                  icon={ListChecks}
                  title="No Questions Added Yet"
                  description="Use the Add Question form to add the first MCQ to this examination."
                />
              ) : (
                questions.map((q, idx) => (
                  <article key={q.questionId} className="card question-item-card">
                    <div
                      style={{
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'space-between',
                        gap: '10px',
                      }}
                    >
                      <span className="badge badge-primary">
                        Question {idx + 1} (ID #{q.questionId})
                      </span>

                      <span className="badge badge-neutral">
                        {q.marks} {q.marks === 1 ? 'Mark' : 'Marks'}
                      </span>
                    </div>

                    <div
                      style={{
                        marginTop: '10px',
                        marginBottom: '8px',
                        display: 'flex',
                        flexWrap: 'wrap',
                        gap: '8px',
                      }}
                    >
                      <span className="badge badge-neutral">
                        Topic: {q.topic || 'Uncategorized'}
                      </span>

                      <span className="badge badge-neutral">
                        Difficulty: {q.difficulty || 'MEDIUM'}
                      </span>
                    </div>

                    <p
                      style={{
                        fontSize: '15.5px',
                        fontWeight: 700,
                        color: 'var(--color-ink-900)',
                      }}
                    >
                      {q.questionText}
                    </p>

                    <div className="question-options-grid">
                      {[
                        { key: 'A', val: q.optionA },
                        { key: 'B', val: q.optionB },
                        { key: 'C', val: q.optionC },
                        { key: 'D', val: q.optionD },
                      ].map((opt) => (
                        <div key={opt.key} className="question-option-chip">
                          <span className="question-option-key">{opt.key}</span>
                          <span>{opt.val}</span>
                        </div>
                      ))}
                    </div>
                  </article>
                ))
              )}
            </div>

            {/* Add Question Form */}
            <section className="card card-padded">
              <div
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: '10px',
                  marginBottom: '6px',
                }}
              >
                <div
                  style={{
                    width: 34,
                    height: 34,
                    borderRadius: 9,
                    background: 'var(--color-teal-50)',
                    color: 'var(--color-teal-600)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                  }}
                >
                  <Plus size={18} />
                </div>

                <h2 style={{ fontSize: '18px', fontWeight: 700 }}>
                  Add MCQ Question
                </h2>
              </div>

              <p
                style={{
                  fontSize: '13.5px',
                  color: 'var(--color-ink-500)',
                  marginBottom: '16px',
                }}
              >
                Adds a new question to{' '}
                <strong>{selectedExam?.examName || `Exam #${selectedExamId}`}</strong>.
              </p>

              <form
                onSubmit={handleAddQuestion}
                style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}
                noValidate
              >
                {submitSuccess ? (
                  <div className="alert alert-success" role="status">
                    <CheckCircle2 size={17} style={{ flexShrink: 0, marginTop: '2px' }} />
                    <span>{submitSuccess}</span>
                  </div>
                ) : null}

                {submitError ? (
                  <div className="alert alert-error" role="alert">
                    <AlertCircle size={17} style={{ flexShrink: 0, marginTop: '2px' }} />
                    <span>{submitError}</span>
                  </div>
                ) : null}

                <div className="form-group">
                  <label htmlFor="q-text" className="form-label">
                    Question Text *
                  </label>

                  <textarea
                    id="q-text"
                    rows={3}
                    className={`form-control ${fieldErrors.questionText ? 'is-invalid' : ''}`}
                    placeholder="Enter the question prompt..."
                    value={questionText}
                    onChange={(e) => {
                      setQuestionText(e.target.value);
                      if (fieldErrors.questionText) {
                        setFieldErrors((p) => ({ ...p, questionText: '' }));
                      }
                    }}
                    disabled={saving}
                  />

                  {fieldErrors.questionText ? (
                    <span className="form-error">{fieldErrors.questionText}</span>
                  ) : null}
                </div>

                {/* Topic Field */}
                <div className="form-group">
                  <label htmlFor="q-topic" className="form-label">
                    Question Topic *
                  </label>

                  <input
                    id="q-topic"
                    type="text"
                    maxLength={100}
                    className={`form-control ${fieldErrors.topic ? 'is-invalid' : ''}`}
                    placeholder="Example: Java Basics, OOP, SQL, Arrays"
                    value={topic}
                    onChange={(e) => {
                      setTopic(e.target.value);
                      if (fieldErrors.topic) {
                        setFieldErrors((p) => ({ ...p, topic: '' }));
                      }
                    }}
                    disabled={saving}
                  />

                  {fieldErrors.topic ? (
                    <span className="form-error">{fieldErrors.topic}</span>
                  ) : (
                    <span style={{ fontSize: '12px', color: 'var(--color-ink-500)' }}>
                      Maximum 100 characters. Questions with the same topic will be
                      grouped for performance analysis.
                    </span>
                  )}
                </div>

                {/* Difficulty Field */}
                <div className="form-group">
                  <label htmlFor="q-difficulty" className="form-label">
                    Difficulty Level *
                  </label>

                  <select
                    id="q-difficulty"
                    className={`form-control ${fieldErrors.difficulty ? 'is-invalid' : ''}`}
                    value={difficulty}
                    onChange={(e) => {
                      setDifficulty(e.target.value);
                      if (fieldErrors.difficulty) {
                        setFieldErrors((p) => ({ ...p, difficulty: '' }));
                      }
                    }}
                    disabled={saving}
                  >
                    <option value="EASY">Easy</option>
                    <option value="MEDIUM">Medium</option>
                    <option value="HARD">Hard</option>
                  </select>

                  {fieldErrors.difficulty ? (
                    <span className="form-error">{fieldErrors.difficulty}</span>
                  ) : (
                    <span style={{ fontSize: '12px', color: 'var(--color-ink-500)' }}>
                      Choose the expected difficulty of this question.
                    </span>
                  )}
                </div>

                {[
                  { id: 'q-opt-a', label: 'Option A *', val: optionA, setter: setOptionA, key: 'optionA' },
                  { id: 'q-opt-b', label: 'Option B *', val: optionB, setter: setOptionB, key: 'optionB' },
                  { id: 'q-opt-c', label: 'Option C *', val: optionC, setter: setOptionC, key: 'optionC' },
                  { id: 'q-opt-d', label: 'Option D *', val: optionD, setter: setOptionD, key: 'optionD' },
                ].map((opt) => (
                  <div key={opt.id} className="form-group">
                    <label htmlFor={opt.id} className="form-label">
                      {opt.label}
                    </label>

                    <input
                      id={opt.id}
                      type="text"
                      className={`form-control ${fieldErrors[opt.key] ? 'is-invalid' : ''}`}
                      placeholder={`Enter ${opt.label.replace(' *', '')}`}
                      value={opt.val}
                      onChange={(e) => {
                        opt.setter(e.target.value);
                        if (fieldErrors[opt.key]) {
                          setFieldErrors((p) => ({ ...p, [opt.key]: '' }));
                        }
                      }}
                      disabled={saving}
                    />

                    {fieldErrors[opt.key] ? (
                      <span className="form-error">{fieldErrors[opt.key]}</span>
                    ) : null}
                  </div>
                ))}

                <div className="admin-form-grid">
                  <div className="form-group">
                    <label htmlFor="q-correct" className="form-label">
                      Correct Option *
                    </label>

                    <select
                      id="q-correct"
                      className={`form-control ${fieldErrors.correctOption ? 'is-invalid' : ''}`}
                      value={correctOption}
                      onChange={(e) => setCorrectOption(e.target.value)}
                      disabled={saving}
                    >
                      <option value="A">Option A</option>
                      <option value="B">Option B</option>
                      <option value="C">Option C</option>
                      <option value="D">Option D</option>
                    </select>

                    {fieldErrors.correctOption ? (
                      <span className="form-error">{fieldErrors.correctOption}</span>
                    ) : null}
                  </div>

                  <div className="form-group">
                    <label htmlFor="q-marks" className="form-label">
                      Marks *
                    </label>

                    <input
                      id="q-marks"
                      type="number"
                      min={1}
                      step={1}
                      className={`form-control ${fieldErrors.marks ? 'is-invalid' : ''}`}
                      value={marks}
                      onChange={(e) => {
                        setMarks(e.target.value);
                        if (fieldErrors.marks) {
                          setFieldErrors((p) => ({ ...p, marks: '' }));
                        }
                      }}
                      disabled={saving}
                    />

                    {fieldErrors.marks ? (
                      <span className="form-error">{fieldErrors.marks}</span>
                    ) : null}
                  </div>
                </div>

                <button type="submit" className="btn btn-teal" disabled={saving}>
                  {saving ? 'Adding Question...' : 'Add Question'}
                </button>
              </form>
            </section>
          </div>
        </>
      )}
    </AdminLayout>
  );
}
