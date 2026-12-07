async function appel(chemin, options = {}) {
  const reponse = await fetch(chemin, {
    ...options,
    headers: { Accept: 'application/json', ...options.headers },
  })
  if (reponse.status === 204) return null
  const corps = await reponse.json().catch(() => ({}))
  if (!reponse.ok) {
    throw new Error(corps.erreur || corps.message || `Erreur ${reponse.status}`)
  }
  return corps
}

export const listerBeneficiaires = () => appel('/query/beneficiaires/all')
export const listerVirements = () => appel('/query/virements/all')

export function creerBeneficiaire(beneficiaire) {
  return appel('/commands/beneficiaires/add', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(beneficiaire),
  })
}

export function creerVirement(virement) {
  return appel('/commands/virements/add', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(virement),
  })
}

export function changerEtat(id, etat) {
  return appel(`/commands/virements/${id}/etat`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ etat }),
  })
}
