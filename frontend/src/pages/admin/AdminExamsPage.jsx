
import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  AlertCircle,
  Award,
  BookOpenCheck,
  CalendarClock,
  CheckCircle2,
  Clock,
  ListChecks,
  Plus,
  Save,
} from 'lucide-react';
import { AdminLayout } from '../../components/common/AdminLayout';
import {
  EmptyState,
  ErrorBanner,
  LoadingSpinner,
} from '../../components/common/Feedback';
import { examService } from '../../services/examService';
import { extractApiError } from '../../services/apiClient';
import { formatDateTime } from '../../hooks/useCountdown';
import './AdminPortal.css';

const createScheduleDraft = (exam) => ({
  alwaysAvailable: !exam.startTime && !exam.endTime,
  startTime: exam.startTime ? String(exam.startTime).slice(0, 16) : '',
  endTime: exam.endTime ? String(exam.endTime).slice(0, 16) : '',
});

const STATUS_META = {
  ALWAYS_AVAILABLE: { label: 'Always Available', badgeClass: 'badge-success' },
  AVAILABLE: { label: 'Available Now', badgeClass: 'badge-success' },
  UPCOMING: { label: 'Upcoming', badgeClass: 'badge-primary' },
  EXPIRED: { label: 'Expired', badgeClass: 'badge-danger' },
  INVALID_SCHEDULE: { label: 'Invalid Schedule', badgeClass: 'badge-warning' },
};

const getStatusMeta = (status) =>
  STATUS_META[status] || {
    label: status || 'Not Set',
    badgeClass: 'badge-neutral',
  };

export function AdminExamsPage() {
  const [exams, setExams] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');

  const [scheduleDrafts, setScheduleDrafts] = useState({});
  const [savingScheduleId, setSavingScheduleId] = useState(null);
  const [scheduleFeedback, setScheduleFeedback] = useState({});

  // Create exam form state
  const [examName, setExamName] = useState('');
  const [description, setDescription] = useState('');
  const [durationMinutes, setDurationMinutes] = useState('30');
  const [totalMarks, setTotalMarks] = useState('20');
  const [adaptiveEnabled, setAdaptiveEnabled] = useState(false);
  const [fieldErrors, setFieldErrors] = useState({});
  const [submitError, setSubmitError] = useState('');
  const [submitSuccess, setSubmitSuccess] = useState('');
  const [creating, setCreating] = useState(false);

  const loadExams = useCallback(async () => {
    setLoading(true);
    setLoadError('');

    try {
      const list = await examService.getAllExams();
      const examList = Array.isArray(list) ? list : [];

      setExams(examList);

      const drafts = {};
      examList.forEach((exam) => {
        drafts[exam.examId] = createScheduleDraft(exam);
      });

      setScheduleDrafts(drafts);
    } catch (err) {
      setLoadError(extractApiError(err, 'Unable to load examinations.'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadExams();
  }, [loadExams]);

  const updateScheduleDraft = (examId, changes) => {
    setScheduleDrafts((previous) => ({
      ...previous,
      [examId]: {
        ...previous[examId],
        ...changes,
      },
    }));

    setScheduleFeedback((previous) => ({
      ...previous,
      [examId]: null,
    }));
  };

  const handleSaveSchedule = async (examId) => {
    const draft = scheduleDrafts[examId];

    if (!draft) return;

    if (!draft.alwaysAvailable) {
      if (!draft.startTime || !draft.endTime) {
        setScheduleFeedback((previous) => ({
          ...previous,
          [examId]: {
            type: 'error',
            text: 'Please enter both start and end date/time.',
          },
        }));
        return;
      }

      if (draft.endTime <= draft.startTime) {
        setScheduleFeedback((previous) => ({
          ...previous,
          [examId]: {
            type: 'error',
            text: 'End date/time must be later than start date/time.',
          },
        }));
        return;
      }
    }

    setSavingScheduleId(examId);
    setScheduleFeedback((previous) => ({
      ...previous,
      [examId]: null,
    }));

    try {
      const payload = draft.alwaysAvailable
        ? {
            startTime: null,
            endTime: null,
          }
        : {
            startTime: `${draft.startTime}:00`,
            endTime: `${draft.endTime}:00`,
          };

      await examService.updateExamSchedule(examId, payload);

      await loadExams();

      setScheduleFeedback((previous) => ({
        ...previous,
        [examId]: {
          type: 'success',
          text: draft.alwaysAvailable
            ? 'Set to Always Available.'
            : 'Schedule saved successfully.',
        },
      }));
    } catch (err) {
      setScheduleFeedback((previous) => ({
        ...previous,
        [examId]: {
          type: 'error',
          text: extractApiError(err, 'Unable to save schedule.'),
        },
      }));
    } finally {
      setSavingScheduleId(null);
    }
  };

  const validate = () => {
    const errors = {};
    const trimmedName = examName.trim();
    const durationNum = Number(durationMinutes);
    const marksNum = Number(totalMarks);

    if (!trimmedName) {
      errors.examName = 'Exam name is required.';
    } else if (trimmedName.length > 150) {
      errors.examName = 'Exam name cannot exceed 150 characters.';
    }

    if (!Number.isInteger(durationNum) || durationNum < 1) {
      errors.durationMinutes =
        'Duration must be a whole number of at least 1 minute.';
    }

    if (!Number.isInteger(marksNum) || marksNum < 1) {
      errors.totalMarks =
        'Total marks must be a whole number of at least 1.';
    }

    setFieldErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleCreateExam = async (e) => {
    e.preventDefault();
    setSubmitError('');
    setSubmitSuccess('');

    if (!validate()) return;

    setCreating(true);

    try {
      const created = await examService.createExam({
        examName: examName.trim(),
        description: description.trim(),
        durationMinutes: Number(durationMinutes),
        totalMarks: Number(totalMarks),
        adaptiveEnabled,
      });

      setSubmitSuccess(
        `Examination "${created.examName}" created (Exam #${created.examId}).`
      );

      setExamName('');
      setDescription('');
      setDurationMinutes('30');
      setTotalMarks('20');
      setAdaptiveEnabled(false);
      setFieldErrors({});

      await loadExams();
    } catch (err) {
      setSubmitError(extractApiError(err, 'Failed to create examination.'));
    } finally {
      setCreating(false);
    }
  };

  return (
    <AdminLayout
      title="Manage Examinations"
      subtitle="View examinations, manage questions and set exam schedules"
    >
      <div className="admin-exams-layout">
        {/* Examination Cards */}
        <div>
          <div
            style={{
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'space-between',
              flexWrap: 'wrap',
              gap: '10px',
              marginBottom: '14px',
            }}
          >
            <h2 style={{ fontSize: '18px', fontWeight: 700 }}>
              Published Examinations ({exams.length})
            </h2>
          </div>

          {loadError ? (
            <div style={{ marginBottom: '16px' }}>
              <ErrorBanner message={loadError} onRetry={loadExams} />
            </div>
          ) : null}

          {loading ? (
            <LoadingSpinner label="Loading examinations..." fullHeight />
          ) : exams.length === 0 ? (
            <EmptyState
              icon={BookOpenCheck}
              title="No Examinations Yet"
              description="Use the Create Examination form to publish your first assessment."
            />
          ) : (
            <div className="exam-admin-list">
              {exams.map((exam) => {
                const draft =
                  scheduleDrafts[exam.examId] || createScheduleDraft(exam);
                const saving = savingScheduleId === exam.examId;
                const statusMeta = getStatusMeta(exam.availabilityStatus);
                const feedback = scheduleFeedback[exam.examId];
                const hasSavedWindow = Boolean(
                  exam.startTime && exam.endTime
                );

                return (
                  <article key={exam.examId} className="card exam-admin-card">
                    {/* Card Header */}
                    <div className="exam-admin-card-header">
                      <div className="exam-admin-card-title-group">
                        <div className="exam-admin-badges">
                          <span
                            className="badge badge-neutral"
                            style={{ fontFamily: 'var(--font-mono)' }}
                          >
                            Exam #{exam.examId}
                          </span>

                          <span className={`badge ${statusMeta.badgeClass}`}>
                            {statusMeta.label}
                          </span>

                          <span
                            className={`badge ${
                              exam.adaptiveEnabled
                                ? 'badge-primary'
                                : 'badge-neutral'
                            }`}
                          >
                            {exam.adaptiveEnabled
                              ? 'Adaptive Exam'
                              : 'Normal Exam'}
                          </span>
                        </div>

                        <h3 className="exam-admin-title">
                          {exam.examName}
                        </h3>

                        <p className="exam-admin-description">
                          {exam.description || 'No description provided.'}
                        </p>
                      </div>

                      <div className="exam-admin-card-actions">
                        <Link
                          to={`/admin/exams/${exam.examId}/questions`}
                          className="btn btn-sm btn-secondary"
                        >
                          <ListChecks size={15} />
                          Manage Questions
                        </Link>
                      </div>
                    </div>

                    {/* Metadata */}
                    <div className="exam-admin-meta">
                      <span className="exam-admin-meta-item">
                        <Clock size={15} color="#4f46e5" />
                        {exam.durationMinutes} min
                      </span>

                      <span className="exam-admin-meta-item">
                        <Award size={15} color="#0d9488" />
                        {exam.totalMarks} marks
                      </span>

                      {hasSavedWindow ? (
                        <span className="exam-admin-meta-item">
                          <CalendarClock size={15} color="#64748b" />
                          <span>
                            {formatDateTime(exam.startTime)} &ndash;{' '}
                            {formatDateTime(exam.endTime)}
                          </span>
                        </span>
                      ) : null}
                    </div>

                    {/* Scheduling Section */}
                    <div className="exam-schedule-panel">
                      <div className="exam-schedule-header">
                        <span className="exam-schedule-heading">
                          <CalendarClock size={16} color="#0d9488" />
                          <span>Availability Schedule</span>
                        </span>

                        <label className="schedule-toggle-label">
                          <input
                            type="checkbox"
                            checked={Boolean(draft.alwaysAvailable)}
                            onChange={(e) =>
                              updateScheduleDraft(exam.examId, {
                                alwaysAvailable: e.target.checked,
                              })
                            }
                            disabled={saving}
                          />
                          <span>Always Available</span>
                        </label>
                      </div>

                      {draft.alwaysAvailable ? (
                        <p className="exam-schedule-always-note">
                          Date and time restrictions are disabled. Saving
                          keeps this exam always available to students.
                        </p>
                      ) : (
                        <div className="schedule-inputs-grid">
                          <div className="form-group">
                            <label
                              htmlFor={`exam-start-${exam.examId}`}
                              className="form-label"
                            >
                              Start Date &amp; Time (IST)
                            </label>

                            <input
                              id={`exam-start-${exam.examId}`}
                              type="datetime-local"
                              step="60"
                              className="form-control"
                              value={draft.startTime || ''}
                              onChange={(e) =>
                                updateScheduleDraft(exam.examId, {
                                  startTime: e.target.value,
                                })
                              }
                              disabled={saving}
                            />
                          </div>

                          <div className="form-group">
                            <label
                              htmlFor={`exam-end-${exam.examId}`}
                              className="form-label"
                            >
                              End Date &amp; Time (IST)
                            </label>

                            <input
                              id={`exam-end-${exam.examId}`}
                              type="datetime-local"
                              step="60"
                              className="form-control"
                              value={draft.endTime || ''}
                              onChange={(e) =>
                                updateScheduleDraft(exam.examId, {
                                  endTime: e.target.value,
                                })
                              }
                              disabled={saving}
                            />
                          </div>
                        </div>
                      )}

                      <div className="exam-schedule-footer">
                        <div style={{ flex: 1, minWidth: '180px' }}>
                          {feedback ? (
                            <div
                              role="status"
                              className={`exam-schedule-feedback ${
                                feedback.type === 'success'
                                  ? 'is-success'
                                  : 'is-error'
                              }`}
                            >
                              {feedback.type === 'success' ? (
                                <CheckCircle2
                                  size={15}
                                  style={{ flexShrink: 0 }}
                                />
                              ) : (
                                <AlertCircle
                                  size={15}
                                  style={{ flexShrink: 0 }}
                                />
                              )}
                              <span>{feedback.text}</span>
                            </div>
                          ) : null}
                        </div>

                        <button
                          type="button"
                          className="btn btn-sm btn-primary"
                          onClick={() => handleSaveSchedule(exam.examId)}
                          disabled={saving}
                        >
                          <Save size={14} />
                          <span>
                            {saving ? 'Saving...' : 'Save Schedule'}
                          </span>
                        </button>
                      </div>
                    </div>
                  </article>
                );
              })}
            </div>
          )}
        </div>

        {/* Create Exam Form */}
        <section className="card card-padded admin-create-exam-card">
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
                flexShrink: 0,
              }}
            >
              <Plus size={18} />
            </div>

            <h2 style={{ fontSize: '18px', fontWeight: 700 }}>
              Create Examination
            </h2>
          </div>

          <p
            style={{
              fontSize: '13.5px',
              color: 'var(--color-ink-500)',
              marginBottom: '18px',
            }}
          >
            Fill in the details below to publish a new examination. New
            examinations are always available by default.
          </p>

          <form
            onSubmit={handleCreateExam}
            style={{
              display: 'flex',
              flexDirection: 'column',
              gap: '15px',
            }}
            noValidate
          >
            {submitSuccess && (
              <div className="alert alert-success" role="status">
                <CheckCircle2
                  size={17}
                  style={{ flexShrink: 0, marginTop: '2px' }}
                />
                <span>{submitSuccess}</span>
              </div>
            )}

            {submitError && (
              <div className="alert alert-error" role="alert">
                <AlertCircle
                  size={17}
                  style={{ flexShrink: 0, marginTop: '2px' }}
                />
                <span>{submitError}</span>
              </div>
            )}

            <div className="form-group">
              <label htmlFor="exam-name" className="form-label">
                Exam Name *
              </label>

              <input
                id="exam-name"
                type="text"
                className={`form-control ${
                  fieldErrors.examName ? 'is-invalid' : ''
                }`}
                placeholder="e.g., Java Core Assessment"
                value={examName}
                onChange={(e) => {
                  setExamName(e.target.value);
                  if (fieldErrors.examName) {
                    setFieldErrors((p) => ({ ...p, examName: '' }));
                  }
                }}
                disabled={creating}
              />

              {fieldErrors.examName && (
                <span className="form-error">
                  {fieldErrors.examName}
                </span>
              )}
            </div>

            <div className="form-group">
              <label htmlFor="exam-description" className="form-label">
                Description
              </label>

              <textarea
                id="exam-description"
                rows={3}
                className="form-control"
                placeholder="Topics covered, difficulty level, or scope..."
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                disabled={creating}
              />
            </div>

            <div className="admin-form-grid">
              <div className="form-group">
                <label htmlFor="exam-duration" className="form-label">
                  Duration (Minutes) *
                </label>

                <input
                  id="exam-duration"
                  type="number"
                  min={1}
                  step={1}
                  className={`form-control ${
                    fieldErrors.durationMinutes ? 'is-invalid' : ''
                  }`}
                  value={durationMinutes}
                  onChange={(e) => {
                    setDurationMinutes(e.target.value);
                    if (fieldErrors.durationMinutes) {
                      setFieldErrors((p) => ({
                        ...p,
                        durationMinutes: '',
                      }));
                    }
                  }}
                  disabled={creating}
                />

                {fieldErrors.durationMinutes && (
                  <span className="form-error">
                    {fieldErrors.durationMinutes}
                  </span>
                )}
              </div>

              <div className="form-group">
                <label htmlFor="exam-marks" className="form-label">
                  Total Marks *
                </label>

                <input
                  id="exam-marks"
                  type="number"
                  min={1}
                  step={1}
                  className={`form-control ${
                    fieldErrors.totalMarks ? 'is-invalid' : ''
                  }`}
                  value={totalMarks}
                  onChange={(e) => {
                    setTotalMarks(e.target.value);
                    if (fieldErrors.totalMarks) {
                      setFieldErrors((p) => ({
                        ...p,
                        totalMarks: '',
                      }));
                    }
                  }}
                  disabled={creating}
                />

                {fieldErrors.totalMarks && (
                  <span className="form-error">
                    {fieldErrors.totalMarks}
                  </span>
                )}
              </div>
            </div>

            {/* Adaptive Exam Option */}
            <div
              style={{
                padding: '14px',
                border: '1px solid var(--color-border, #e2e8f0)',
                borderRadius: '10px',
                display: 'flex',
                flexDirection: 'column',
                gap: '8px',
              }}
            >
              <label
                htmlFor="adaptive-enabled"
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: '10px',
                  fontWeight: 600,
                  cursor: 'pointer',
                }}
              >
                <input
                  id="adaptive-enabled"
                  type="checkbox"
                  checked={adaptiveEnabled}
                  onChange={(e) => setAdaptiveEnabled(e.target.checked)}
                  disabled={creating}
                />
                Enable Adaptive Exam
              </label>

              <p
                style={{
                  fontSize: '13px',
                  color: 'var(--color-ink-500)',
                  margin: 0,
                  lineHeight: 1.5,
                }}
              >
                Adaptive exams select 20 questions based on the student's
                previous performance. Add at least 20 categorized questions
                with suitable difficulty levels before using this option.
              </p>
            </div>

            <button
              type="submit"
              className="btn btn-teal"
              disabled={creating}
            >
              {creating ? 'Creating Examination...' : 'Create Examination'}
            </button>
          </form>
        </section>
      </div>
    </AdminLayout>
  );
}
