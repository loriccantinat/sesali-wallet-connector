import { useState, useEffect } from 'react';
import { QRCodeSVG } from 'qrcode.react';

interface PresentationInitResponse {
  transaction_id?: string;
  presentation_id?: string;
  client_id?: string;
  request_uri?: string;
  [key: string]: any;
}

export function App() {
  const [loading, setLoading] = useState<boolean>(false);
  const [transactionId, setTransactionId] = useState<string | null>(null);
  const [qrUri, setQrUri] = useState<string | null>(null);
  const [status, setStatus] = useState<string>('IDLE');
  const [extractedData, setExtractedData] = useState<any>(null);

const handleRequestIdentity = async () => {
    setLoading(true);
    setStatus('INITIALIZING');
    setExtractedData(null);
    setQrUri(null);

    try {
      const res = await fetch('http://localhost:8080/api/wallet/init', {
        method: 'POST',
      });
      const data: PresentationInitResponse = await res.json();

      const id = data.transaction_id || data.presentation_id;
      
      // Sécurisation TypeScript pour encodeURIComponent
      let uri = data.request_uri || '';
      if (!uri && data.client_id && data.request_uri) {
        uri = `openid4vp://?client_id=${encodeURIComponent(data.client_id)}&request_uri=${encodeURIComponent(data.request_uri)}`;
      } else if (!uri) {
        uri = JSON.stringify(data);
      }

      if (id) {
        setTransactionId(id);
        setQrUri(uri);
        setStatus('WAITING_FOR_SCAN');
      }
    } catch (err) {
      console.error("Erreur d'initialisation :", err);
      setStatus('ERROR');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!transactionId || status === 'COMPLETED' || status === 'ERROR') return;

    const interval = setInterval(async () => {
      try {
        const res = await fetch(`http://localhost:8080/api/wallet/status/${transactionId}`);
        const data = await res.json();

        if (data && (data.status === 'SUBMITTED' || data.status === 'COMPLETED' || data.presentation_submission)) {
          setStatus('COMPLETED');
          setExtractedData(data);
          clearInterval(interval);
        }
      } catch (err) {
        console.error('Erreur de polling :', err);
      }
    }, 2500);

    return () => clearInterval(interval);
  }, [transactionId, status]);

  return (
    <div style={{ fontFamily: 'system-ui, sans-serif', maxWidth: 700, margin: '40px auto', padding: 24, border: '1px solid #e0e0e0', borderRadius: 8 }}>
      <h2>Poste Soignant : Identification Patient EUDI</h2>
      <p style={{ color: '#555' }}>Démonstrateur d'acquisition d'identité décentralisée sans saisie manuelle</p>

      <button
        onClick={handleRequestIdentity}
        disabled={loading}
        style={{
          padding: '10px 20px',
          backgroundColor: '#005fb8',
          color: '#fff',
          border: 'none',
          borderRadius: 4,
          cursor: loading ? 'not-allowed' : 'pointer',
          fontWeight: 600,
        }}
      >
        {loading ? 'Génération...' : "Demander l'identité du patient (PID)"}
      </button>

      <div style={{ marginTop: 24 }}>
        <strong>Statut : </strong>
        <span style={{ color: status === 'COMPLETED' ? 'green' : status === 'ERROR' ? 'red' : '#e67e22' }}>
          {status}
        </span>
      </div>

      {qrUri && status === 'WAITING_FOR_SCAN' && (
        <div style={{ marginTop: 24, textAlign: 'center', padding: 20, background: '#f9f9f9', borderRadius: 6 }}>
          <p>Présentez ce QR Code au patient pour scan via son application EUDI Wallet :</p>
          <div style={{ display: 'inline-block', background: '#fff', padding: 16, borderRadius: 8 }}>
            <QRCodeSVG value={qrUri} size={256} />
          </div>
          <p style={{ fontSize: 12, color: '#888', wordBreak: 'break-all', marginTop: 12 }}>
            Session ID : {transactionId}
          </p>
        </div>
      )}

      {status === 'COMPLETED' && extractedData && (
        <div style={{ marginTop: 24, padding: 16, backgroundColor: '#eef9f1', border: '1px solid #b7eb8f', borderRadius: 6 }}>
          <h3 style={{ color: '#276749', margin: '0 0 12px 0' }}>Identité patient certifiée reçue</h3>
          <pre style={{ background: '#fff', padding: 12, borderRadius: 4, overflowX: 'auto', fontSize: 13 }}>
            {JSON.stringify(extractedData, null, 2)}
          </pre>
        </div>
      )}
    </div>
  );
}

export default App;