
import { useEffect, useState } from 'react';
import './App.css';

const API = 'http://localhost:8080/api/credit-risk';

const categoryFields = [
  {
    key: 'checking',
    column: 0,
    label: 'Checking Account Status',
    options: [
      ['A11', 'No checking account / balance below 0 DM'],
      ['A12', '0–200 DM'],
      ['A13', '200 DM or more'],
      ['A14', 'No checking account'],
    ],
  },
  {
    key: 'history',
    column: 2,
    label: 'Credit History',
    options: [
      ['A30', 'No credits / all credits paid'],
      ['A31', 'All credits at this bank paid'],
      ['A32', 'Existing credits paid duly'],
      ['A33', 'Delayed payments in the past'],
      ['A34', 'Critical account / other credits'],
    ],
  },
  {
    key: 'purpose',
    column: 3,
    label: 'Loan Purpose',
    options: [
      ['A40', 'Car (new)'],
      ['A41', 'Car (used)'],
      ['A410', 'Others'],
      ['A42', 'Furniture / equipment'],
      ['A43', 'Radio / television'],
      ['A44', 'Domestic appliances'],
      ['A45', 'Repairs'],
      ['A46', 'Education'],
      ['A48', 'Retraining'],
      ['A49', 'Business'],
    ],
  },
  {
    key: 'savings',
    column: 5,
    label: 'Savings Account',
    options: [
      ['A61', 'Below 100 DM'],
      ['A62', '100–500 DM'],
      ['A63', '500–1,000 DM'],
      ['A64', '1,000 DM or more'],
      ['A65', 'Unknown / no savings account'],
    ],
  },
  {
    key: 'employment',
    column: 6,
    label: 'Employment Duration',
    options: [
      ['A71', 'Unemployed'],
      ['A72', 'Less than 1 year'],
      ['A73', '1–4 years'],
      ['A74', '4–7 years'],
      ['A75', '7 years or more'],
    ],
  },
  {
    key: 'personalStatus',
    column: 8,
    label: 'Personal Status and Sex',
    options: [
      ['A91', 'Male: divorced / separated'],
      ['A92', 'Female: divorced / separated / married'],
      ['A93', 'Male: single'],
      ['A94', 'Male: married / widowed'],
    ],
  },
  {
    key: 'debtors',
    column: 9,
    label: 'Other Debtors / Guarantors',
    options: [
      ['A101', 'None'],
      ['A102', 'Co-applicant'],
      ['A103', 'Guarantor'],
    ],
  },
  {
    key: 'property',
    column: 11,
    label: 'Property',
    options: [
      ['A121', 'Real estate'],
      ['A122', 'Building society savings / life insurance'],
      ['A123', 'Car or other'],
      ['A124', 'Unknown / no property'],
    ],
  },
  {
    key: 'installmentPlans',
    column: 13,
    label: 'Other Installment Plans',
    options: [
      ['A141', 'Bank'],
      ['A142', 'Stores'],
      ['A143', 'None'],
    ],
  },
  {
    key: 'housing',
    column: 14,
    label: 'Housing',
    options: [
      ['A151', 'Rent'],
      ['A152', 'Own'],
      ['A153', 'For free'],
    ],
  },
  {
    key: 'job',
    column: 16,
    label: 'Job',
    options: [
      ['A171', 'Unemployed / unskilled non-resident'],
      ['A172', 'Unskilled resident'],
      ['A173', 'Skilled employee / official'],
      ['A174', 'Management / self-employed / highly qualified'],
    ],
  },
  {
    key: 'telephone',
    column: 18,
    label: 'Telephone',
    options: [
      ['A191', 'No telephone'],
      ['A192', 'Telephone registered in own name'],
    ],
  },
  {
    key: 'foreignWorker',
    column: 19,
    label: 'Foreign Worker',
    options: [
      ['A201', 'Yes'],
      ['A202', 'No'],
    ],
  },
];

const numericFields = [
  { key: 'duration', label: 'Credit Duration', hint: 'Months', min: 1, max: 72 },
  { key: 'creditAmount', label: 'Credit Amount', hint: 'DM', min: 1, max: 1000000 },
  { key: 'installmentRate', label: 'Installment Rate', hint: '1–4', min: 1, max: 4 },
  { key: 'residenceDuration', label: 'Present Residence Duration', hint: 'Years', min: 1, max: 4 },  { key: 'age', label: 'Age', hint: 'Years', min: 18, max: 100 },
  { key: 'existingCredits', label: 'Existing Credits at This Bank', hint: 'Count', min: 1, max: 4 },
  { key: 'dependents', label: 'Number of Dependents', hint: 'Count', min: 1, max: 2 },
];

const initialForm = {
  duration: '',
  creditAmount: '',
  installmentRate: '',
  residenceDuration: '',
  age: '',
  existingCredits: '',
  dependents: '',
  checking: '',
  history: '',
  purpose: '',
  savings: '',
  employment: '',
  personalStatus: '',
  debtors: '',
  property: '',
  installmentPlans: '',
  housing: '',
  job: '',
  telephone: '',
  foreignWorker: '',
};

function App() {
  const [page, setPage] = useState('overview');
  const [assessments, setAssessments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [form, setForm] = useState(initialForm);
  const [submitting, setSubmitting] = useState(false);
  const [result, setResult] = useState(null);
  const [formError, setFormError] = useState('');

  const fetchAssessments = async () => {
    try {
      setError('');
      const response = await fetch(`${API}/history`);
      if (!response.ok) throw new Error(`Server error: ${response.status}`);
      const data = await response.json();
      setAssessments(data);
    } catch (err) {
      setError(err.message || 'Could not connect to backend.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAssessments();
  }, []);

  const goodCount = assessments.filter(
    (item) => item.prediction === 'Good Credit'
  ).length;

  const badCount = assessments.filter(
    (item) => item.prediction === 'Bad Credit'
  ).length;

  const total = assessments.length;
  const goodPercentage = total ? (goodCount / total) * 100 : 0;
  const badPercentage = total ? (badCount / total) * 100 : 0;

  const updateField = (key, value) => {
    setForm((previous) => ({ ...previous, [key]: value }));
  };

  const createFeatureVector = () => {
    const numericValues = [
      Number(form.duration),
      Number(form.creditAmount),
      Number(form.installmentRate),
      Number(form.residenceDuration),
      Number(form.age),
      Number(form.existingCredits),
      Number(form.dependents),
    ];

    const categoricalValues = [];

    // Keep the exact category order used in credit_processed.csv.
    categoryFields.forEach((field) => {
      const selectedCode = form[field.key];
      const sortedCodes = field.options
        .map(([code]) => code)
        .sort();

      sortedCodes.forEach((code) => {
        categoricalValues.push(code === selectedCode ? 1 : 0);
      });
    });

    return [...numericValues, ...categoricalValues];
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setFormError('');
    setResult(null);

    const missingField = Object.entries(form).find(
      ([, value]) => value === ''
    );

    if (missingField) {
      setFormError('Please complete all fields before submitting.');
      return;
    }

    const numericCheck = numericFields.every((field) => {
      const value = Number(form[field.key]);
      return (
        Number.isFinite(value) &&
        value >= field.min &&
        value <= field.max
      );
    });

    if (!numericCheck) {
      setFormError('Please check the numeric values and their allowed ranges.');
      return;
    }

    const features = createFeatureVector();

    if (features.length !== 61) {
      setFormError(`Feature count error: expected 61, got ${features.length}.`);
      return;
    }

    try {
      setSubmitting(true);

      const response = await fetch(`${API}/predict`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ features }),
      });

      if (!response.ok) {
        const message = await response.text();
        throw new Error(message || `Server error: ${response.status}`);
      }

      const prediction = await response.json();
      setResult(prediction);
      await fetchAssessments();
    } catch (err) {
      setFormError(err.message || 'Prediction could not be completed.');
    } finally {
      setSubmitting(false);
    }
  };

  const openAssessment = () => {
    setForm(initialForm);
    setResult(null);
    setFormError('');
    setPage('assessment');
  };

  const formatDate = (date) => {
    if (!date) return '—';
    return new Date(date).toLocaleString('en-GB', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <a
          className="brand"
          href="#overview"
          onClick={(e) => { e.preventDefault(); setPage('overview'); }}
        >
          <span className="brand-mark">f.</span>
          <span>finsight</span>
        </a>

        <div className="sidebar-label">WORKSPACE</div>

        <nav className="navigation">
          <a
            href="#overview"
            className={`nav-link ${page === 'overview' ? 'selected' : ''}`}
            onClick={(e) => { e.preventDefault(); setPage('overview'); }}
          >
            <span className="nav-icon">⌂</span>
            Overview
          </a>

          <a
            href="#assessment"
            className={`nav-link ${page === 'assessment' ? 'selected' : ''}`}
            onClick={(e) => { e.preventDefault(); openAssessment(); }}
          >
            <span className="nav-icon">＋</span>
            New assessment
          </a>

          <a
            href="#history"
            className={`nav-link ${page === 'history' ? 'selected' : ''}`}
            onClick={(e) => { e.preventDefault(); setPage('history'); }}
          >
            <span className="nav-icon">↗</span>
            Assessment history
          </a>

          <a
            href="#analytics"
            className={`nav-link ${page === 'analytics' ? 'selected' : ''}`}
            onClick={(e) => { e.preventDefault(); setPage('analytics'); }}
          >
            <span className="nav-icon">▥</span>
            Analytics
          </a>
        </nav>

        <div className="sidebar-bottom">
          <div className="workspace-caption">CURRENT WORKSPACE</div>
          <div className="workspace-name">
            <span className="workspace-avatar">F</span>
            <span>Finsight Project</span>
          </div>
          <div className="sidebar-divider"></div>
          <div className="user-profile">
            <div className="user-avatar">A</div>
            <div>
              <strong>Administrator</strong>
              <span>Project workspace</span>
            </div>
          </div>
        </div>
      </aside>

      <main className="main-area">
        {page === 'assessment' && (
          <>
            <header className="page-header">
              <div>
                <div className="breadcrumb">WORKSPACE <span>/</span> NEW ASSESSMENT</div>
                <h1>New assessment</h1>
                <p className="page-subtitle">
                  Enter applicant information to generate a credit classification.
                </p>
              </div>
              <div className="header-status">
                <span className="online-indicator"></span>
                Credit model ready
              </div>
            </header>

            {result ? (
              <section className="result-panel">
                <p className="form-eyebrow">ASSESSMENT COMPLETED</p>
                <h2>Prediction result</h2>
                <div className={`result-classification ${
                  result.prediction === 'Good Credit' ? 'result-good' : 'result-bad'
                }`}>
                  {result.prediction}
                </div>
                <div className="result-grid">
                  <div>
                    <span>Risk score</span>
                    <strong>{Number(result.riskScore).toFixed(2)}</strong>
                  </div>
                  <div>
                    <span>Bad Credit probability</span>
                    <strong>{(Number(result.badCreditProbability) * 100).toFixed(2)}%</strong>
                  </div>
                  <div>
                    <span>Decision threshold</span>
                    <strong>{(Number(result.threshold) * 100).toFixed(0)}%</strong>
                  </div>
                  <div>
                    <span>Reference</span>
                    <strong>#{String(result.predictionId ?? '').padStart(4, '0')}</strong>
                  </div>
                </div>
                <p className="model-note">
                  This is a model classification based on the German Credit dataset.
                  It is not a guarantee of repayment or an actual observed default probability.
                </p>
                <div className="result-actions">
                  <button className="primary-button" onClick={openAssessment}>
                    New assessment
                  </button>
                  <button className="secondary-button" onClick={() => setPage('history')}>
                    View history
                  </button>
                  <button className="secondary-button" onClick={() => setPage('overview')}>
                    Back to overview
                  </button>
                </div>
              </section>
            ) : (
              <form className="assessment-form" onSubmit={handleSubmit}>
                <div className="form-intro">
                  <div>
                    <h2>Applicant information</h2>
                    <p>All fields are required to generate a prediction.</p>
                  </div>
                  <span className="form-count">20 INPUT FIELDS</span>
                </div>

                <section className="form-section">
                  <div className="form-section-heading">
                    <span className="form-section-number">01</span>
                    <div>
                      <h3>Credit details</h3>
                      <p>Loan amount, duration and repayment information</p>
                    </div>
                  </div>
                  <div className="form-grid">
                    {numericFields.slice(0, 3).map((field) => (
                      <label className="form-field" key={field.key}>
                        <span>{field.label}</span>
                        <small>{field.hint}</small>
                        <input
                          type="number"
                          min={field.min}
                          max={field.max}
                          step="1"
                          value={form[field.key]}
                          onChange={(e) => updateField(field.key, e.target.value)}
                          placeholder={`Enter ${field.label.toLowerCase()}`}
                          required
                        />
                      </label>
                    ))}
                    {categoryFields.slice(0, 3).map((field) => (
                      <label className="form-field" key={field.key}>
                        <span>{field.label}</span>
                        <select
                          value={form[field.key]}
                          onChange={(e) => updateField(field.key, e.target.value)}
                          required
                        >
                          <option value="">Select an option</option>
                          {field.options.map(([code, label]) => (
                            <option value={code} key={code}>{label}</option>
                          ))}
                        </select>
                      </label>
                    ))}
                  </div>
                </section>

                <section className="form-section">
                  <div className="form-section-heading">
                    <span className="form-section-number">02</span>
                    <div>
                      <h3>Financial background</h3>
                      <p>Savings, employment and existing financial commitments</p>
                    </div>
                  </div>
                  <div className="form-grid">
                    {categoryFields.slice(3, 5).map((field) => (
                      <label className="form-field" key={field.key}>
                        <span>{field.label}</span>
                        <select
                          value={form[field.key]}
                          onChange={(e) => updateField(field.key, e.target.value)}
                          required
                        >
                          <option value="">Select an option</option>
                          {field.options.map(([code, label]) => (
                            <option value={code} key={code}>{label}</option>
                          ))}
                        </select>
                      </label>
                    ))}
                    {numericFields.slice(3).map((field) => (
                      <label className="form-field" key={field.key}>
                        <span>{field.label}</span>
                        <small>{field.hint}</small>
                        <input
                          type="number"
                          min={field.min}
                          max={field.max}
                          step="1"
                          value={form[field.key]}
                          onChange={(e) => updateField(field.key, e.target.value)}
                          placeholder={`Enter ${field.label.toLowerCase()}`}
                          required
                        />
                      </label>
                    ))}
                    {categoryFields.slice(5, 8).map((field) => (
                      <label className="form-field" key={field.key}>
                        <span>{field.label}</span>
                        <select
                          value={form[field.key]}
                          onChange={(e) => updateField(field.key, e.target.value)}
                          required
                        >
                          <option value="">Select an option</option>
                          {field.options.map(([code, label]) => (
                            <option value={code} key={code}>{label}</option>
                          ))}
                        </select>
                      </label>
                    ))}
                  </div>
                </section>

                <section className="form-section">
                  <div className="form-section-heading">
                    <span className="form-section-number">03</span>
                    <div>
                      <h3>Personal and employment details</h3>
                      <p>Housing, occupation and additional applicant information</p>
                    </div>
                  </div>
                  <div className="form-grid">
                    {categoryFields.slice(8).map((field) => (
                      <label className="form-field" key={field.key}>
                        <span>{field.label}</span>
                        <select
                          value={form[field.key]}
                          onChange={(e) => updateField(field.key, e.target.value)}
                          required
                        >
                          <option value="">Select an option</option>
                          {field.options.map(([code, label]) => (
                            <option value={code} key={code}>{label}</option>
                          ))}
                        </select>
                      </label>
                    ))}
                  </div>
                </section>

                {formError && (
                  <div className="form-error">{formError}</div>
                )}

                <div className="form-submit-row">
                  <p>All 20 fields are required. Your information is sent to the Finsight prediction API.</p>
                  <button className="primary-button" type="submit" disabled={submitting}>
                    {submitting ? 'Analyzing...' : 'Generate prediction →'}
                  </button>
                </div>
              </form>
            )}
          </>
        )}

        {page === 'overview' && (
          <>
            <header className="page-header">
              <div>
                <div className="breadcrumb">WORKSPACE <span>/</span> OVERVIEW</div>
                <h1>Overview</h1>
                <p className="page-subtitle">A clear view of your credit assessment activity.</p>
              </div>
              <div className="header-status">
                <span className="online-indicator"></span>
                {error ? 'Backend disconnected' : 'Backend connected'}
              </div>
            </header>

            {error && <div className="form-error">{error}</div>}

            <section className="portfolio-section">
              <div className="section-topline">
                <div>
                  <h2>Portfolio summary</h2>
                  <p>Assessment activity across your workspace</p>
                </div>
                <span className="date-filter">ALL TIME <span>⌄</span></span>
              </div>
              <div className="summary-strip">
                <div className="summary-item">
                  <span>Total assessments</span>
                  <strong>{loading ? '—' : total}</strong>
                  <small>Recorded evaluations</small>
                </div>
                <div className="summary-item">
                  <span>Good credit</span>
                  <strong className="positive-value">{loading ? '—' : goodCount}</strong>
                  <small>Lower predicted risk</small>
                </div>
                <div className="summary-item">
                  <span>Bad credit</span>
                  <strong className="negative-value">{loading ? '—' : badCount}</strong>
                  <small>Higher predicted risk</small>
                </div>
                <div className="summary-item">
                  <span>Decision threshold</span>
                  <strong>40%</strong>
                  <small>Bad Credit probability</small>
                </div>
              </div>
            </section>

            <section className="analysis-section" id="analytics">
              <div className="section-topline">
                <div>
                  <h2>Risk distribution</h2>
                  <p>Breakdown by model classification</p>
                </div>
              </div>
              <div className="distribution-panel">
                <div className="distribution-row">
                  <div className="distribution-label">
                    <span className="risk-dot good-dot"></span>
                    <span>Good Credit</span>
                    <strong>{loading ? '—' : goodCount}</strong>
                  </div>
                  <div className="bar-track">
                    <div className="bar-fill good-fill" style={{ width: `${goodPercentage}%` }}></div>
                  </div>
                  <span className="distribution-percent">{loading ? '—' : `${goodPercentage.toFixed(0)}%`}</span>
                </div>
                <div className="distribution-row">
                  <div className="distribution-label">
                    <span className="risk-dot bad-dot"></span>
                    <span>Bad Credit</span>
                    <strong>{loading ? '—' : badCount}</strong>
                  </div>
                  <div className="bar-track">
                    <div className="bar-fill bad-fill" style={{ width: `${badPercentage}%` }}></div>
                  </div>
                  <span className="distribution-percent">{loading ? '—' : `${badPercentage.toFixed(0)}%`}</span>
                </div>
                <p className="chart-footnote">
                  Based on {total} recorded assessments. This distribution describes model classifications, not actual default rates.
                </p>
              </div>
            </section>

            <section className="history-section">
              <div className="section-topline">
                <div>
                  <h2>Recent assessments</h2>
                  <p>The latest credit risk evaluations</p>
                </div>
                <button className="text-link-button" onClick={() => setPage('history')}>View all assessments ↗</button>
              </div>
              <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th>REFERENCE</th>
                      <th>DATE</th>
                      <th>CLASSIFICATION</th>
                      <th>RISK SCORE</th>
                      <th>BAD CREDIT PROBABILITY</th>
                    </tr>
                  </thead>
                  <tbody>
                    {loading ? (
                      <tr><td colSpan="5">Loading assessments...</td></tr>
                    ) : assessments.length === 0 ? (
                      <tr><td colSpan="5">No assessments recorded yet.</td></tr>
                    ) : assessments.slice().reverse().slice(0, 5).map((item) => (
                      <tr key={item.id}>
                        <td className="reference-cell">#{String(item.id).padStart(4, '0')}</td>
                        <td>{formatDate(item.createdAt)}</td>
                        <td>
                          <span className={`classification ${item.prediction === 'Good Credit' ? 'classification-good' : 'classification-bad'}`}>
                            <span></span>{item.prediction}
                          </span>
                        </td>
                        <td>{Number(item.riskScore).toFixed(2)}</td>
                        <td>{(Number(item.badCreditProbability) * 100).toFixed(2)}%</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <div className="table-bottom">
                <span>Showing {Math.min(total, 5)} of {total} assessments</span>
                <span>Data stored in PostgreSQL</span>
              </div>
            </section>

            <section className="model-section">
              <div className="model-heading">
                <div>
                  <h2>Model configuration</h2>
                  <p>Information about the active classification model</p>
                </div>
                <span className="model-state">INITIALIZED</span>
              </div>
              <div className="model-details">
                <div><span>Algorithm</span><strong>Logistic Regression</strong></div>
                <div><span>Input features</span><strong>61</strong></div>
                <div><span>Training dataset</span><strong>1,000 records</strong></div>
                <div><span>Decision threshold</span><strong>0.40</strong></div>
              </div>
              <p className="model-note">
                Model configuration is shown for reference. Evaluation metrics are reported separately from live predictions.
              </p>
            </section>
          </>
        )}

        {page === 'history' && (
          <>
            <header className="page-header">
              <div>
                <div className="breadcrumb">WORKSPACE <span>/</span> HISTORY</div>
                <h1>Assessment history</h1>
                <p className="page-subtitle">All credit risk evaluations stored in your workspace.</p>
              </div>
              <button className="primary-button" onClick={openAssessment}>＋ New assessment</button>
            </header>
            <section className="history-section">
              <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th>REFERENCE</th>
                      <th>DATE</th>
                      <th>CLASSIFICATION</th>
                      <th>RISK SCORE</th>
                      <th>BAD CREDIT PROBABILITY</th>
                    </tr>
                  </thead>
                  <tbody>
                    {assessments.slice().reverse().map((item) => (
                      <tr key={item.id}>
                        <td className="reference-cell">#{String(item.id).padStart(4, '0')}</td>
                        <td>{formatDate(item.createdAt)}</td>
                        <td>{item.prediction}</td>
                        <td>{Number(item.riskScore).toFixed(2)}</td>
                        <td>{(Number(item.badCreditProbability) * 100).toFixed(2)}%</td>
                      </tr>
                    ))}
                    {!loading && assessments.length === 0 && (
                      <tr><td colSpan="5">No assessments recorded yet.</td></tr>
                    )}
                  </tbody>
                </table>
              </div>
            </section>
          </>
        )}

        {page === 'analytics' && (
          <>
            <header className="page-header">
              <div>
                <div className="breadcrumb">WORKSPACE <span>/</span> ANALYTICS</div>
                <h1>Analytics</h1>
                <p className="page-subtitle">Classification distribution across recorded assessments.</p>
              </div>
            </header>
            <section className="portfolio-section">
              <div className="summary-strip">
                <div className="summary-item"><span>Total assessments</span><strong>{total}</strong></div>
                <div className="summary-item"><span>Good Credit</span><strong className="positive-value">{goodCount}</strong></div>
                <div className="summary-item"><span>Bad Credit</span><strong className="negative-value">{badCount}</strong></div>
                <div className="summary-item"><span>Threshold</span><strong>40%</strong></div>
              </div>
            </section>
            <section className="analysis-section">
              <div className="distribution-panel">
                <div className="distribution-row">
                  <div className="distribution-label"><span className="risk-dot good-dot"></span><span>Good Credit</span><strong>{goodCount}</strong></div>
                  <div className="bar-track"><div className="bar-fill good-fill" style={{ width: `${goodPercentage}%` }}></div></div>
                  <span className="distribution-percent">{goodPercentage.toFixed(0)}%</span>
                </div>
                <div className="distribution-row">
                  <div className="distribution-label"><span className="risk-dot bad-dot"></span><span>Bad Credit</span><strong>{badCount}</strong></div>
                  <div className="bar-track"><div className="bar-fill bad-fill" style={{ width: `${badPercentage}%` }}></div></div>
                  <span className="distribution-percent">{badPercentage.toFixed(0)}%</span>
                </div>
                <p className="chart-footnote">Based on {total} recorded assessments. These are model classifications, not actual default rates.</p>
              </div>
            </section>
          </>
        )}

        <footer className="page-footer">
          <span>FINSIGHT <span className="footer-separator">/</span> CREDIT RISK INTELLIGENCE</span>
          <span>Powered by machine learning</span>
        </footer>
      </main>
    </div>
  );
}

export default App;
