export function getApiErrorMessage(error, fallback = 'Something went wrong') {
  return (
    error?.response?.data?.message ||
    error?.response?.data?.error?.message ||
    error?.message ||
    fallback
  )
}

export function isPasswordChangeRequiredError(error) {
  const message = error?.response?.data?.message
  return error?.response?.status === 403 && message === 'Password change required before continuing.'
}
