import { Alert } from "antd";

interface Props {
  message: string;
}

const ErrorAlert = ({ message }: Props) => {
  return <Alert type="error" message={message} showIcon />;
};

export default ErrorAlert;
