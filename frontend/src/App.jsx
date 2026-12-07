import { useEffect, useState } from 'react'
import { changerEtat, creerBeneficiaire, creerVirement, listerBeneficiaires, listerVirements } from './api'

const vide = { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' }
const virementVide = { beneficiaireId: '', ribCompteDebite: '', montant: '', description: '', type: 'NORMAL' }

export default function App() {
  const [beneficiaires, setBeneficiaires] = useState([])
  const [virements, setVirements] = useState([])
  const [formulaire, setFormulaire] = useState(vide)
  const [virement, setVirement] = useState(virementVide)
  const [message, setMessage] = useState('')
  const [erreur, setErreur] = useState('')

  async function charger() {
    const [listeBeneficiaires, listeVirements] = await Promise.all([listerBeneficiaires(), listerVirements()])
    setBeneficiaires(listeBeneficiaires)
    setVirements(listeVirements)
  }

  useEffect(() => {
    charger().catch((e) => setErreur(e.message))
  }, [])

  async function executer(action, succes) {
    setErreur('')
    setMessage('')
    try {
      await action()
      setMessage(succes)
      await new Promise((resoudre) => setTimeout(resoudre, 400))
      await charger()
      return true
    } catch (e) {
      setErreur(e.message)
      return false
    }
  }

  return (
    <>
      <header>
        <div>
          <p className="marque">ENSET — examen systèmes distribués</p>
          <h1>Gestion des bénéficiaires et des virements</h1>
        </div>
        <p className="passerelle">API Gateway · localhost:8888</p>
      </header>

      {(message || erreur) && <p className={erreur ? 'banniere erreur' : 'banniere'}>{erreur || message}</p>}

      <main>
        <section>
          <h2>Bénéficiaires</h2>
          <form onSubmit={(e) => {
            e.preventDefault()
            executer(() => creerBeneficiaire(formulaire), 'Bénéficiaire créé.').then((ok) => ok && setFormulaire(vide))
          }}>
            <label>Nom<input value={formulaire.nom} onChange={(e) => setFormulaire({ ...formulaire, nom: e.target.value })} required /></label>
            <label>Prénom<input value={formulaire.prenom} onChange={(e) => setFormulaire({ ...formulaire, prenom: e.target.value })} required /></label>
            <label>RIB (24 chiffres)<input value={formulaire.rib} onChange={(e) => setFormulaire({ ...formulaire, rib: e.target.value })} required /></label>
            <label>Type
              <select value={formulaire.type} onChange={(e) => setFormulaire({ ...formulaire, type: e.target.value })}>
                <option value="PHYSIQUE">Personne physique</option>
                <option value="MORALE">Personne morale</option>
              </select>
            </label>
            <button type="submit">Enregistrer</button>
          </form>
          <table>
            <thead><tr><th>Nom</th><th>RIB</th><th>Type</th></tr></thead>
            <tbody>
              {beneficiaires.map((b) => (
                <tr key={b.id}><td>{b.prenom} {b.nom}</td><td className="mono">{b.rib}</td><td>{b.type}</td></tr>
              ))}
            </tbody>
          </table>
        </section>

        <section>
          <h2>Virements</h2>
          <form onSubmit={(e) => {
            e.preventDefault()
            executer(
              () => creerVirement({ ...virement, montant: Number(virement.montant) }),
              'Virement créé en attente.',
            ).then((ok) => ok && setVirement({ ...virementVide, beneficiaireId: virement.beneficiaireId }))
          }}>
            <label>Bénéficiaire
              <select value={virement.beneficiaireId} onChange={(e) => setVirement({ ...virement, beneficiaireId: e.target.value })} required>
                <option value="">Choisir</option>
                {beneficiaires.map((b) => <option key={b.id} value={b.id}>{b.prenom} {b.nom}</option>)}
              </select>
            </label>
            <label>RIB débité<input value={virement.ribCompteDebite} onChange={(e) => setVirement({ ...virement, ribCompteDebite: e.target.value })} required /></label>
            <label>Montant (DH, &gt; 100)<input type="number" step="0.01" value={virement.montant} onChange={(e) => setVirement({ ...virement, montant: e.target.value })} required /></label>
            <label>Description<input value={virement.description} onChange={(e) => setVirement({ ...virement, description: e.target.value })} required /></label>
            <label>Type
              <select value={virement.type} onChange={(e) => setVirement({ ...virement, type: e.target.value })}>
                <option value="NORMAL">Normal</option>
                <option value="INSTANTANE">Instantané</option>
              </select>
            </label>
            <button type="submit">Créer le virement</button>
          </form>
          <table>
            <thead><tr><th>Montant</th><th>État</th><th>Action</th></tr></thead>
            <tbody>
              {virements.map((v) => (
                <tr key={v.id}>
                  <td>{v.montant} DH<br /><span className="detail">{v.description}</span></td>
                  <td><span className={`etat ${v.etat}`}>{v.etat}</span></td>
                  <td>
                    {v.etat === 'PENDING' && ['EXECUTED', 'REJECTED', 'CANCELED'].map((etat) => (
                      <button key={etat} type="button" className="secondaire" onClick={() => executer(() => changerEtat(v.id, etat), `État passé à ${etat}.`)}>{etat}</button>
                    ))}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      </main>
    </>
  )
}
